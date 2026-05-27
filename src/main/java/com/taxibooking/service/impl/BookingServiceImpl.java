package com.taxibooking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.taxibooking.dto.*;
import com.taxibooking.entity.BookingOrder;
import com.taxibooking.entity.User;
import com.taxibooking.entity.VehicleType;
import com.taxibooking.mapper.BookingOrderMapper;
import com.taxibooking.mapper.UserMapper;
import com.taxibooking.mapper.VehicleTypeMapper;
import com.taxibooking.service.AiAssistant;
import com.taxibooking.service.AirportRagService;
import com.taxibooking.service.BookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final VehicleTypeMapper vehicleTypeMapper;
    private final BookingOrderMapper bookingOrderMapper;
    private final UserMapper userMapper;
    private final AiAssistant aiAssistant;
    private final AirportRagService airportRagService;

    @Override
    public List<VehicleType> getVehicleTypes() {
        return vehicleTypeMapper.selectList(
            new LambdaQueryWrapper<VehicleType>().orderByAsc(VehicleType::getSortOrder)
        );
    }

    @Override
    @Transactional
    public BookingOrder submit(BookingRequest request) {
        User user = userMapper.selectById(request.getUserId());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        VehicleType vt = vehicleTypeMapper.selectById(request.getVehicleTypeId());
        if (vt == null) {
            throw new RuntimeException("车辆类型不存在");
        }

        if (user.getPoints() < vt.getPointsCost()) {
            throw new RuntimeException("积分不足，需要：" + vt.getPointsCost()
                + "，可用：" + user.getPoints());
        }

        LocalDateTime travelTime;
        try {
            travelTime = LocalDateTime.parse(request.getTravelTime(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        } catch (DateTimeParseException e) {
            throw new RuntimeException("出行时间格式错误，应为：yyyy-MM-dd HH:mm");
        }

        // 扣减积分
        user.setPoints(user.getPoints() - vt.getPointsCost());
        userMapper.updateById(user);

        // 创建订单
        BookingOrder order = new BookingOrder();
        order.setOrderNo("TB" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4));
        order.setUserId(user.getId());
        order.setDeparture(request.getDeparture());
        order.setDestination(request.getDestination());
        order.setTravelTime(travelTime);
        order.setVehicleTypeId(vt.getId());
        order.setVehicleTypeName(vt.getName());
        order.setPointsCost(vt.getPointsCost());
        order.setStatus(0);
        bookingOrderMapper.insert(order);

        log.info("订单已创建：{}，用户ID：{}，扣除积分：{}",
            order.getOrderNo(), user.getId(), vt.getPointsCost());
        return order;
    }

    @Override
    public Page<BookingOrder> getOrders(Long userId, int page, int size) {
        Page<BookingOrder> p = new Page<>(page, size);
        return bookingOrderMapper.selectPage(p,
            new LambdaQueryWrapper<BookingOrder>()
                .eq(BookingOrder::getUserId, userId)
                .orderByDesc(BookingOrder::getCreateTime));
    }

    @Override
    public int getUserPoints(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        return user.getPoints();
    }

    @Override
    public AiFillResponse aiFill(AiFillRequest request) {
        if (request.getText() == null || request.getText().isBlank()) {
            throw new RuntimeException("输入内容为空");
        }

        String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        AiFillResponse response = new AiFillResponse();

        try {
            // RAG: 从机场知识库检索相关内容
            String ragContext = airportRagService.searchRelevant(request.getText(), 3);
            log.info("RAG 检索结果：{}", ragContext);

            BookingExtractionResult extracted = aiAssistant.extract(
                request.getMemoryId(), request.getText(), currentDate, ragContext);
            log.info("AI 提取结果：{}", extracted);

            response.setDeparture(extracted.getDeparture());
            response.setDestination(extracted.getDestination());
            response.setTravelTime(extracted.getTravelTime());
            response.setVehicleTypeCode(extracted.getVehicleType());

            // 匹配数据库中的车辆类型
            if (extracted.getVehicleType() != null) {
                VehicleType vt = vehicleTypeMapper.selectOne(
                    new LambdaQueryWrapper<VehicleType>()
                        .eq(VehicleType::getCode, extracted.getVehicleType().toLowerCase())
                );
                if (vt != null) {
                    response.setVehicleTypeId(vt.getId());
                    response.setVehicleTypeName(vt.getName());
                    response.setPointsCost(vt.getPointsCost());
                }
            }

            // 检查字段完整度
            boolean complete = isNotBlank(response.getDeparture())
                && isNotBlank(response.getDestination())
                && isNotBlank(response.getTravelTime())
                && response.getVehicleTypeId() != null;

            response.setComplete(complete);

            if (!complete) {
                StringBuilder missing = new StringBuilder();
                if (!isNotBlank(response.getDeparture())) missing.append("出发地、");
                if (!isNotBlank(response.getDestination())) missing.append("目的地、");
                if (!isNotBlank(response.getTravelTime())) missing.append("出行时间、");
                if (response.getVehicleTypeId() == null) missing.append("车辆类型、");
                response.setMissingFields(missing.substring(0, missing.length() - 1));
            }
        } catch (Exception e) {
            log.error("AI 提取失败", e);
            throw new RuntimeException("AI服务不可用：" + e.getMessage());
        }

        return response;
    }

    private boolean isNotBlank(String s) {
        return s != null && !s.isBlank();
    }
}

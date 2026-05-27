package com.taxibooking.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.taxibooking.dto.AiFillRequest;
import com.taxibooking.dto.AiFillResponse;
import com.taxibooking.dto.BookingRequest;
import com.taxibooking.entity.BookingOrder;
import com.taxibooking.entity.VehicleType;

import java.util.List;

public interface BookingService {
    List<VehicleType> getVehicleTypes();
    BookingOrder submit(BookingRequest request);
    Page<BookingOrder> getOrders(Long userId, int page, int size);
    AiFillResponse aiFill(AiFillRequest request);
    int getUserPoints(Long userId);
}

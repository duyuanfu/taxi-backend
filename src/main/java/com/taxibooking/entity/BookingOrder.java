package com.taxibooking.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("booking_order")
public class BookingOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long userId;
    private String departure;
    private String destination;
    private LocalDateTime travelTime;
    private Long vehicleTypeId;
    private String vehicleTypeName;
    private Integer pointsCost;
    /** 0-pending, 1-confirmed, 2-cancelled */
    private Integer status;
    private LocalDateTime createTime;
}

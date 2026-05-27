package com.taxibooking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BookingRequest {
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotBlank(message = "出发地不能为空")
    private String departure;

    @NotBlank(message = "目的地不能为空")
    private String destination;

    @NotBlank(message = "出行时间不能为空")
    private String travelTime;

    @NotNull(message = "车辆类型不能为空")
    private Long vehicleTypeId;
}

package com.taxibooking.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("vehicle_type")
public class VehicleType {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String code;
    private Integer pointsCost;
    private String description;
    private Integer sortOrder;
    private LocalDateTime createTime;
}

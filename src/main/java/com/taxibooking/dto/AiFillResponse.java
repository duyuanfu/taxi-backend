package com.taxibooking.dto;

import lombok.Data;

@Data
public class AiFillResponse {
    private String departure;
    private String destination;
    private String travelTime;
    private String vehicleTypeCode;
    private String vehicleTypeName;
    private Long vehicleTypeId;
    private Integer pointsCost;
    private boolean complete;
    private String missingFields;
}

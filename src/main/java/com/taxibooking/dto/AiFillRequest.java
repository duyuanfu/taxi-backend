package com.taxibooking.dto;

import lombok.Data;

@Data
public class AiFillRequest {
    private String memoryId;
    private String text;
}

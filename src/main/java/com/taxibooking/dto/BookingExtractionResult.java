package com.taxibooking.dto;

import lombok.Data;

/**
 * POJO returned by LLM via @AiService structured output.
 * Field names and descriptions guide the LLM's JSON output.
 */
@Data
public class BookingExtractionResult {
    private String departure;
    private String destination;
    private String travelTime;
    private String vehicleType;
}

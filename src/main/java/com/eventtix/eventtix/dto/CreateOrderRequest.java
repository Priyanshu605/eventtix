package com.eventtix.eventtix.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class CreateOrderRequest {

    @NotBlank(message = "Event ID is required")
    private String eventId;

    @NotEmpty(message = "At least one seat must be selected")
    private List<String> seatIds;
}
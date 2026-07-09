package com.eventtix.eventtix.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrderResponse {
    private String orderId;
    private double amount;
    private String currency;
    private String razorpayKeyId; // frontend needs this to open the checkout widget
}
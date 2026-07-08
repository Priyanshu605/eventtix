package com.eventtix.eventtix.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LockResponse {
    private boolean success;
    private String message;
}
package com.example.booking_service.dto;

import lombok.Data;

@Data
public class MessageResponse<T> {
    private String message;
    private T data;
    private int status;
}

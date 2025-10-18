package com.example.taskmenu.dto.response;

import lombok.Data;


@Data
public class PaymentResponse {
    private Long id;
    private Long userId;
    private Double amount;
}

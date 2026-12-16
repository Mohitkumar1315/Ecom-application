package com.app.Ecom_application.DTO;

import java.time.LocalDateTime;

import com.app.Ecom_application.Enities.OrderStatus;

import lombok.Data;

@Data
public class OrderStatusHisttoryResponse 
{
    private Long id;
    private String reason;
    private LocalDateTime changeAt;
    private OrderStatus oldStatus;
    private OrderStatus newStatus;
}

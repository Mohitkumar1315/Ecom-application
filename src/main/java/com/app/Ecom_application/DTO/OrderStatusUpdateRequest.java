package com.app.Ecom_application.DTO;

import com.app.Ecom_application.Enities.OrderStatus;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderStatusUpdateRequest
 {
    @NotNull(message = "Order status is required")
    private OrderStatus status;
}

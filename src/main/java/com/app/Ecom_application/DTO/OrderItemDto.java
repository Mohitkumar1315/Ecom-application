package com.app.Ecom_application.DTO;

import java.math.BigDecimal;

import lombok.Data;

/**
 * OrderItemDto
 */
@Data 
public class OrderItemDto 
{
    private Long id;
    private String product_id;
    private BigDecimal orderPrice;
    private Integer quantity;
}

package com.app.Ecom_application.DTO;

import java.math.BigDecimal;

import lombok.Data;
import lombok.Setter;

/**
 * OrderItemDto
 */
@Data 
@Setter
public class OrderItemDto 
{
    private Long id;
    private Long product_id;
    private  String productName;
    private BigDecimal orderPrice;
    private Integer quantity;
    private BigDecimal subtotal;
}

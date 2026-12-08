package com.app.Ecom_application.DTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data 
public class OrderResponse 
{
    private Long id;
    private BigDecimal totalAmt;
    private String status;
    private List<OrderItemDto> orderItemDto;
    private LocalDateTime crDateTime;
    
}

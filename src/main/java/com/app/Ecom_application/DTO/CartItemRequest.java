package com.app.Ecom_application.DTO;

import lombok.Data;

@Data 
public class CartItemRequest 
{
     private Long  product_id;
     private Integer quantity;
}

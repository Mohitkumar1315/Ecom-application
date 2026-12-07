package com.app.Ecom_application.Services;

import org.springframework.stereotype.Service;

import com.app.Ecom_application.DTO.OrderResponse;

import jakarta.transaction.Transactional;

@Service 
@Transactional 
public class OrderService 
{

    public OrderResponse createOrder(Long userId) 
    {
        //cartItem 
        
        //user is valid or not
        //Calculate the total price or cart
        //Crate the order
        //Clear the cart
        throw new UnsupportedOperationException("Unimplemented method 'createOrder'");
    }

}

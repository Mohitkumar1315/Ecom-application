package com.app.Ecom_application.Services;


import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.app.Ecom_application.DTO.OrderResponse;
import com.app.Ecom_application.Enities.CartItem;
import com.app.Ecom_application.Enities.User;
import com.app.Ecom_application.Repositories.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
@Transactional 
public class OrderService 
{
     private final UserRepository uerResp;
     private final CartService cartservice;
    public Optional<OrderResponse> createOrder(Long userId) 
    {
        //cartItem 
        List<CartItem>userCartItem=cartservice.getUserCart(userId);
        if(userCartItem.isEmpty())
        {
            return Optional.empty();
        }
        //user is valid or not
        Optional<User> user=uerResp.findById(userId);
        if(user.isEmpty()){
            return  Optional.empty();
        }else 
        {
            user.get();
        }
        //Calculate the total price or cart
        BigDecimal totalPrice=userCartItem.stream()
        .map(CartItem::getPrice)
        .reduce(BigDecimal.ZERO,BigDecimal::add);
        //Crate the order
        //Clear the cart
        throw new UnsupportedOperationException("Unimplemented method 'createOrder'");
    }

}

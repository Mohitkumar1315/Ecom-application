package com.app.Ecom_application.Services;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.app.Ecom_application.DTO.OrderResponse;
import com.app.Ecom_application.Enities.CartItem;
import com.app.Ecom_application.Enities.Order;
import com.app.Ecom_application.Enities.OrderStatus;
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
        //user is valid or not
        User user = uerResp.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));
         //cartItem 
        List<CartItem>userCartItem=cartservice.getUserCart(userId);
        if(userCartItem.isEmpty())
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST," Cart is empty");
        }
        //Calculate the total price or cart
       BigDecimal totalPrice = userCartItem.stream()
                .map(item -> item.getPrice()
                        .multiply(BigDecimal.valueOf(
                                item.getQuantity().longValue())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
       
                //Crate the order
        Order order=new Order();
        order.setUser(user);
        order .setTotalAmount(totalPrice);
        order .setStatus(OrderStatus.PENDING);
        LocalDateTime currentTime = LocalDateTime.now();
        order.setCreateATime(currentTime);
        order.setUpDateTime(currentTime);

        //Clear the cart
        throw new UnsupportedOperationException("Unimplemented method 'createOrder'");
    }

}

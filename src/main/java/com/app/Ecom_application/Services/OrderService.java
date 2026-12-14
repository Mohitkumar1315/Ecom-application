package com.app.Ecom_application.Services;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.app.Ecom_application.DTO.OrderItemDto;
import com.app.Ecom_application.DTO.OrderResponse;
import com.app.Ecom_application.Enities.CartItem;
import com.app.Ecom_application.Enities.Order;
import com.app.Ecom_application.Enities.OrderItem;
import com.app.Ecom_application.Enities.OrderStatus;
import com.app.Ecom_application.Enities.User;
import com.app.Ecom_application.Exception.UserNotFoundException;
import com.app.Ecom_application.Repositories.CartItemRepository;
import com.app.Ecom_application.Repositories.OrderRepository;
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
    private final OrderRepository orderRepo;
    private final CartItemRepository cartItemRepo;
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
            // create the OrderItem from the UserItem Cart
            for(CartItem cartItem : userCartItem)
                {
                    OrderItem orderItem=new OrderItem(); 
                    orderItem.setCreatDate(currentTime);
                    orderItem.setUpDateTime(currentTime);
                    orderItem.setProduct(cartItem.getProduct());
                    orderItem.setUnitPrice(cartItem.getPrice());
                    orderItem.setProductQuantity(cartItem.getQuantity().longValue());
                    // Set relationship between Order and OrderItem
                        // OrderItems are saved automatically because of CascadeType.ALL
                    order.addOrderItem(orderItem);  
                } 
        //save the order 
        Order savedOrder=orderRepo.save(order);
        //Clear the cart
        cartItemRepo.deleteAll(userCartItem);
        // 8. Convert Order entity into Response DTO
        return Optional.of(mapSavedOrderToResponse(savedOrder));
       
    }
    private OrderResponse mapSavedOrderToResponse(Order order)
    {
        OrderResponse orderResponse=new OrderResponse();
        orderResponse.setId(order.getId());
        orderResponse.setTotalAmt(order.getTotalAmount());
        orderResponse.setCrDateTime(order.getCreateATime());
        List<OrderItemDto>orderItemDtos=order.getOrderItems().stream()
        .map(item->{
            OrderItemDto orderItemDto=new OrderItemDto();
            orderItemDto.setId(item.getId());
            orderItemDto.setProduct_id(item.getProduct().getId());
            orderItemDto.setOrderPrice(item.getUnitPrice());
            orderItemDto.setQuantity(item.getProductQuantity().intValue());
            return  orderItemDto;
        }).toList();
        orderResponse.setOrderItemDto(orderItemDtos);
        return  orderResponse;
    }
    public List<OrderResponse> getAllOrdersByUser(Long userId)
    {
        List<Order>userOrder=orderRepo.findByUser_IdOrderByCreateATimeDesc(userId);
        return  userOrder.stream().map(this::mapSavedOrderToResponse).toList();   
    }
    public OrderResponse getOrdersByid(Long userId, Long orderId) {
         Optional<User>user=uerResp.findById(userId);
        if(user.isEmpty()){
           throw new UserNotFoundException("User not found for the userId:"+userId);
        }
        Order order = orderRepo.findByIdAndUser_Id(orderId, userId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Order not found for this user"
            ));
         return mapSavedOrderToResponse(order);
        
    }

}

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
import com.app.Ecom_application.DTO.OrderStatusHisttoryResponse;
import com.app.Ecom_application.Enities.CartItem;
import com.app.Ecom_application.Enities.Order;
import com.app.Ecom_application.Enities.OrderItem;
import com.app.Ecom_application.Enities.OrderStatus;
import com.app.Ecom_application.Enities.Product;
import com.app.Ecom_application.Enities.User;
import com.app.Ecom_application.Exception.OrderStatusException;
import com.app.Ecom_application.Exception.UserNotFoundException;
import com.app.Ecom_application.Repositories.CartItemRepository;
import com.app.Ecom_application.Repositories.OrderRepository;
import com.app.Ecom_application.Repositories.OrderStatusHistoryRepository;
import com.app.Ecom_application.Repositories.ProductRepository;
import com.app.Ecom_application.Repositories.UserRepository;
import com.app.Ecom_application.Enities.OrderStatusHistory;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {
    private final UserRepository uerResp;
    private final CartService cartservice;
    private final OrderRepository orderRepo;
    private final CartItemRepository cartItemRepo;
    private final ProductRepository prodcutRepo;
    private final OrderStatusHistoryRepository orderStatusHisRepo;

    public Optional<OrderResponse> createOrder(Long userId) {
        // user is valid or not
        User user = uerResp.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));
        // cartItem
        List<CartItem> userCartItem = cartservice.getUserCart(userId);
        if (userCartItem.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, " Cart is empty");
        }
        // 3. Sort cart items by product ID.
        // This helps acquire locks in a consistent order.
        List<CartItem> sortedCartItem = userCartItem.stream()
                .sorted((a, b) -> a.getProduct().getId().compareTo(b.getProduct().getId())).toList();
        // Calculate the total price or cart
        BigDecimal totalPrice = BigDecimal.ZERO;

        // Crate the order
        Order order = new Order();
        order.setUser(user);
        order.setTotalAmount(totalPrice);
        order.setStatus(OrderStatus.PENDING);
        LocalDateTime currentTime = LocalDateTime.now();
        order.setCreateATime(currentTime);
        order.setUpDateTime(currentTime); 
         //new code for order creation 
        // Lock products, validate stock and deduct it
        for (CartItem cartItem : sortedCartItem) {
            // new code again for Order creation
            Product product = prodcutRepo.findByIdForUpdate(cartItem.getProduct().getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Product not found"));
            if (!product.isActive()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        product.getName() + " is not available");
            }

            if (cartItem.getQuantity() == null
                    || cartItem.getQuantity() <= 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid product quantity");
            }

            if (product.getStockQuantity() == null
                    || product.getStockQuantity() < cartItem.getQuantity()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Insufficient stock for " + product.getName());
            }
            //Deduct the stock quantity
            product.setStockQuantity(product.getStockQuantity()-cartItem.getQuantity());
            //get the total price 
            BigDecimal itemTotal=product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            //totalPrice.add(itemTotal);
            totalPrice = totalPrice.add(itemTotal);
            //Order Item creation 
            OrderItem orderItem=new OrderItem();
            orderItem.setCreatDate(currentTime);
            orderItem.setUpDateTime(currentTime);
            orderItem.setProduct(product);
            orderItem.setUnitPrice(product.getPrice());
            orderItem.setProductQuantity(cartItem.getQuantity().longValue());
           // Set relationship between Order and OrderItem
            //OrderItems are saved automatically because of CascadeType.ALL
            order.addOrderItem(orderItem);
            
            // old code--------
            // OrderItem orderItem=new OrderItem();
            // orderItem.setCreatDate(currentTime);
            // orderItem.setUpDateTime(currentTime);
            // orderItem.setProduct(cartItem.getProduct());
            // orderItem.setUnitPrice(cartItem.getPrice());
            // orderItem.setProductQuantity(cartItem.getQuantity().longValue());
            // Set relationship between Order and OrderItem
            // OrderItems are saved automatically because of CascadeType.ALL
            // order.addOrderItem(orderItem);
        }
        order.setTotalAmount(totalPrice);
        // save the order
        Order savedOrder = orderRepo.save(order);
            //save order history
        saveOrderStatusHistory(savedOrder, null,order.getStatus(), "Order placed Successfully");
        // Clear the cart
        cartItemRepo.deleteAll(userCartItem);
        // 8. Convert Order entity into Response DTO
        return Optional.of(mapSavedOrderToResponse(savedOrder));

    }
    public List<OrderResponse> getAllOrdersByUser(Long userId) {
        List<Order> userOrder = orderRepo.findByUser_IdOrderByCreateATimeDesc(userId);
        return userOrder.stream().map(this::mapSavedOrderToResponse).toList();
    }

    public OrderResponse getOrdersByid(Long userId, Long orderId) {
        Optional<User> user = uerResp.findById(userId);
        if (user.isEmpty()) {
            throw new UserNotFoundException("User not found for the userId:" + userId);
        }
        Order order = orderRepo.findByIdAndUser_Id(orderId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found for this user"));
        return mapSavedOrderToResponse(order);

    }
    @Transactional
    public boolean cancellOrderO(Long orderId, Long userId, String cancellationReasonreason) {
       Order order=orderRepo.findByIdAndUser_Id(orderId, userId)
       .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Order/user is not found"));
      OrderStatus status=order.getStatus();
      if(status!=OrderStatus.PENDING && status!=OrderStatus.CONFIRMED)
      {
        throw new OrderStatusException("Your order is confirmed so you can not cancell the Order");
      }
      //Restoe the product stock
      for(OrderItem orderItem :order.getOrderItems())
      {
        Product product=orderItem.getProduct();
        product.setStockQuantity(product.getStockQuantity()+orderItem.getProductQuantity().intValue());
      }
      order.setCancellationReason(cancellationReasonreason);
      order.setCancelledAt(LocalDateTime.now());
      order.setStatus(OrderStatus.CANCELLED);
      order.setUpDateTime(LocalDateTime.now());
      saveOrderStatusHistory(
        order,
        status,
        OrderStatus.CANCELLED,
        cancellationReasonreason
);
      orderRepo.save(order);
       return  true;
    }   
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus newstatus)
    {
        Order order=orderRepo.findById(orderId).orElseThrow(()->new OrderStatusException("Order not found aganst the id"+orderId));
        OrderStatus currentstatus=order.getStatus();
         if (!isValidStatusTransition(currentstatus, newstatus)) 
            {
              throw new OrderStatusException(
                      "Invalid order status transition: "
                         + currentstatus + " -> " + newstatus
                     );
            }
            order.setStatus(newstatus);
            order.setUpDateTime(LocalDateTime.now());     
             // Save status history
            saveOrderStatusHistory(
            order,
            currentstatus,
            newstatus,
            "Order status updated"
    );  
            orderRepo.save(order);
            return  mapSavedOrderToResponse(order);
    }
    
    private boolean isValidStatusTransition(OrderStatus oldstatus,OrderStatus newstatus)
    {

        return switch(oldstatus){
            case PENDING -> newstatus==OrderStatus.CONFIRMED;
            case CONFIRMED-> newstatus==OrderStatus.PROCESSING;
            case PROCESSING->newstatus==OrderStatus.SHIPPED;
            case SHIPPED->newstatus==OrderStatus.DELIVERED;
            case DELIVERED,CANCELLED ->false;
        };
    }
     private OrderResponse mapSavedOrderToResponse(Order order) {
        OrderResponse orderResponse = new OrderResponse();
        orderResponse.setId(order.getId());
        orderResponse.setTotalAmt(order.getTotalAmount());
        orderResponse.setCrDateTime(order.getCreateATime());
        List<OrderItemDto> orderItemDtos = order.getOrderItems().stream()
                .map(item -> {
                    OrderItemDto orderItemDto = new OrderItemDto();
                    orderItemDto.setId(item.getId());
                    orderItemDto.setProduct_id(item.getProduct().getId());
                    orderItemDto.setOrderPrice(item.getUnitPrice());
                    orderItemDto.setQuantity(item.getProductQuantity().intValue());
                    return orderItemDto;
                }).toList();
        orderResponse.setOrderItemDto(orderItemDtos);
        return orderResponse;
    }
    private void saveOrderStatusHistory(Order order,OrderStatus oldStatus,OrderStatus newStatus,String remark)
    {
        OrderStatusHistory history=new OrderStatusHistory();
                  history.setOrder(order);
                  history.setRemark(remark);
                  history.setOldStatus(oldStatus);
                  history.setNewStatus(newStatus);
                  history.setChangeAt(LocalDateTime.now());
                  orderStatusHisRepo.save(history);
    }
    public List<OrderStatusHisttoryResponse> getOrderHistory(Long userId, Long orderId) 
    {
         // Verify that this order belongs to the requested user
         orderRepo.findByIdAndUser_Id(orderId, userId).orElseThrow(()->new OrderStatusException("Order not found for the user"+userId));
         //Order History
         List<OrderStatusHistory> historyList =orderStatusHisRepo.findByOrder_IdOrderByChangeAtAsc(orderId);
        return historyList.stream()
        .map(history->{
            OrderStatusHisttoryResponse orderHistoryResponse=new OrderStatusHisttoryResponse();
            orderHistoryResponse.setId(history.getId());
            orderHistoryResponse.setNewStatus(history.getNewStatus());
            orderHistoryResponse.setChangeAt(history.getChangeAt());
            orderHistoryResponse.setReason(history.getRemark());
            orderHistoryResponse.setOldStatus(history.getOldStatus());
            return orderHistoryResponse;
        }).toList();
    }
}


//order creation test scecnerio 
// 1. Place an order for 3 products when stock is 10.
// 2. Verify stock becomes 7.
// 3. Try ordering more than available stock.
// 4. Verify stock doesn't change after the failed order.
// 5. Verify the cart isn't deleted when order creation fails.

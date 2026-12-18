package com.app.Ecom_application.controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.app.Ecom_application.DTO.OrderCancellationRequest;
import com.app.Ecom_application.DTO.OrderResponse;
import com.app.Ecom_application.DTO.OrderStatusHisttoryResponse;
import com.app.Ecom_application.DTO.OrderStatusUpdateRequest;
import com.app.Ecom_application.Services.OrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@RestController 
@RequiredArgsConstructor
@RequestMapping("Ecom-order-api")
public class OrderContrlller 
{
    private final OrderService ordeService;
    @GetMapping("test")
    public String testOrderController() {
        return "This is order Controller";
    }
    @PostMapping("create-order")
    public ResponseEntity<?> createOrder(@RequestHeader("X-USER-ID")Long userId) {
         
        // Optional<OrderResponse> orderResponse=ordeService.createOrder(userId);
        // return  orderResponse.map(response->ResponseEntity.status(HttpStatus.CREATED).body(response))
        // .orElseGet(()->ResponseEntity.status(HttpStatus.NOT_FOUND).body("User is  not found or cart is empty"));  //this is given error
      Optional<OrderResponse> orderResponse = ordeService.createOrder(userId);
        if (orderResponse.isPresent()) {
         return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderResponse.get());
            } else {
                 return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("User is not found or cart is empty");
                 }
    }
    @GetMapping("/user-orders")
    public ResponseEntity<List<OrderResponse>>getAllUserProduct(@RequestHeader("X-USER-ID")Long userId)
    {
         List<OrderResponse> orders =
            ordeService.getAllOrdersByUser(userId);
            return ResponseEntity.ok(orders);
                  
    }
    @GetMapping("/getOrder/{orderid}")
    public ResponseEntity<OrderResponse> getOrderbyOrderId(@RequestHeader("X-USER-ID") Long userId,@PathVariable Long orderid){
        OrderResponse orderList=ordeService.getOrdersByid(userId,orderid);
        return ResponseEntity.ok(orderList);
    }
    @DeleteMapping("/cancellOrder/{orderId}")
    public ResponseEntity<String>cancelOrder(@RequestHeader("X-USER-ID")Long userId,
    @PathVariable Long orderId, @Valid @RequestBody OrderCancellationRequest request)
    {
       boolean isOrderCancell=ordeService.cancellOrderO(orderId,userId,request.getCancellationReason());
       if(isOrderCancell)
        {
            return ResponseEntity.ok("Order is Cancelled");
        } 
        return ResponseEntity.ok("Something went wrong");
    }
    @PutMapping("/admin/orders/{orderId}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
        @PathVariable Long orderId,
        @Valid @RequestBody OrderStatusUpdateRequest request) {

        OrderResponse response = ordeService.updateOrderStatus(
            orderId,
            request.getStatus()
    );
    return ResponseEntity.ok(response);
    }
    @GetMapping("/{orderId}/history")
    public ResponseEntity<List<OrderStatusHisttoryResponse>>getOrderHistory(@RequestHeader("X-USER-ID")Long userId 
    ,@PathVariable Long orderId)
    {
        List<OrderStatusHisttoryResponse>history=ordeService.getOrderHistory(userId,orderId);
        return ResponseEntity.ok(history);
    }
    
}

package com.app.Ecom_application.controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.app.Ecom_application.DTO.OrderResponse;
import com.app.Ecom_application.Services.OrderService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;



@RestController 
@AllArgsConstructor 
@RequestMapping("Ecom-order-api")
public class OrderContrlller 
{
    private final OrderService ordeService;
    @GetMapping("path")
    public String testOrderController() {
        return "This is order Controller";
    }
    @PostMapping("create-order")
    public ResponseEntity<OrderResponse> createOrder(@RequestHeader("X-USER-ID")Long userId) {
         
        OrderResponse orderResponse=new OrderResponse();
        orderResponse=ordeService.createOrder(userId);
        return new  ResponseEntity<>(orderResponse,HttpStatus.CREATED);
    }
    
    
}

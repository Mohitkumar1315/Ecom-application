package com.app.Ecom_application.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.app.Ecom_application.DTO.CartItemRequest;
import com.app.Ecom_application.Services.CartService;

import lombok.AllArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;


@RestController 
@AllArgsConstructor 
@RequestMapping("/ecom-cart-api")
public class CartController {

    private final  CartService cartService;  
    @PostMapping("path")
    public ResponseEntity<String> addToCart(@RequestHeader("X-USER-ID")String user_id
         ,@RequestBody CartItemRequest request)
     {
         if(!cartService.addCartRequest(user_id, request))
            {
              return ResponseEntity.badRequest().body("Product is out of stock or user not found");
            } 
            return  ResponseEntity.status(HttpStatus.CREATED).build();
     }
    } 
  

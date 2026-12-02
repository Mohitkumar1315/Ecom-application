package com.app.Ecom_application.controller;
import java.util.*;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.app.Ecom_application.DTO.CartItemRequest;
import com.app.Ecom_application.Enities.CartItem;
import com.app.Ecom_application.Services.CartService;
import org.springframework.http.HttpStatus;
import lombok.AllArgsConstructor;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;



@RestController 
@AllArgsConstructor 
@RequestMapping("/ecom-cart-api")
public class CartController {

    private final  CartService cartService;  
     @GetMapping("test")
    public String testMethod() {
        return new String("This is testing method of CartController");
    }
    @PostMapping("/addCart")
    public ResponseEntity<String> addToCart(@RequestHeader("X-USER-ID")String user_id,@RequestBody CartItemRequest request)
     {
         if(!cartService.addCartRequest(user_id, request))
            {
              return ResponseEntity.badRequest().body("Product is out of stock or user not found");
            } 
            return  ResponseEntity.status(HttpStatus.CREATED).build();
     }
    @DeleteMapping("/deleteCart/{product_id}")
      public ResponseEntity<String> deleteItem(
        @RequestHeader("X-USER-ID") Long userId,
        @PathVariable("product_id") Long productId) 
        {

     boolean isDeleted = cartService.deleteCartItem(userId, productId);

      if (!isDeleted) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Cart item not found");
        }

       return ResponseEntity.ok("Cart item removed successfully");
        }
    @GetMapping("/getUserCart")
    public ResponseEntity<?> getItemOfUser(@RequestHeader("X-USER-ID") Long userId) 
    {
         
    // List<CartItem> cartItems = cartService.getUserCart(userId);

    // if (cartItems == null || cartItems.isEmpty()) {
    //     return ResponseEntity.status(HttpStatus.NOT_FOUND)
    //             .body("Products not found for this user");
    // }
    // return ResponseEntity.ok(cartItems);

    return Optional.ofNullable(cartService.getUserCart(userId))
            .filter(cartItems -> !cartItems.isEmpty())
            .<ResponseEntity<?>>map(ResponseEntity::ok)      //// this  line tell whichn type of to map 
            .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Products not found for this user"));
            
    }  

 } 
  

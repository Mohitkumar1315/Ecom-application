package com.app.Ecom_application.Services;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import com.app.Ecom_application.DTO.CartItemRequest;
import com.app.Ecom_application.Enities.CartItem;
import com.app.Ecom_application.Enities.Product;
import com.app.Ecom_application.Enities.User;
import com.app.Ecom_application.Repositories.CartItemRepository;
import com.app.Ecom_application.Repositories.ProductRepository;
import com.app.Ecom_application.Repositories.UserRepository;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
@Service 
@AllArgsConstructor 
public class CartService 
{
     ProductRepository productRepo; 
     UserRepository userRepo;
     CartItemRepository cartItemRepo;
     public boolean addCartRequest(String userId,CartItemRequest request)
    {
        Optional<Product> prodOpt=productRepo.findById(request.getProduct_id());
        if(prodOpt.isEmpty())
        return  false;
        Product product=prodOpt.get();
        if(product.getStockQuantity()<request.getQuantity())
        return false;

        Optional<User> useropt=userRepo.findById((Long.valueOf(userId)));
        if(useropt.isEmpty())
        {
            return  false;
        }
        User user= useropt.get();
        CartItem existCartItem=cartItemRepo.findByUser_IdAndProduct_Id(user.getId(),request.getProduct_id());
        if(existCartItem!=null)
        {
            //update the quantity and price 
            int newQuantity=existCartItem.getQuantity()+request.getQuantity();
            existCartItem.setQuantity(newQuantity);
            existCartItem.setPrice(
               product.getPrice().multiply(BigDecimal.valueOf(newQuantity))
                
            );
            cartItemRepo.save(existCartItem);
        }else 
        {
            // add the product into the cart`
            CartItem  newCartItems=new CartItem();
            newCartItems.setUser(user);
            newCartItems.setProduct(product);
            newCartItems.setQuantity(request.getQuantity());
            newCartItems.setPrice(product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
            cartItemRepo.save(newCartItems);
        }
      return    true;
    }
    @Transactional 
     public boolean deleteCartItem(Long user_id, Long product_id) 
     {
        Optional<Product> prodOpt=productRepo.findById(product_id);
        if(prodOpt.isEmpty())
        return  false;
        Optional<User> useropt=userRepo.findById((user_id));
        if(useropt.isEmpty())
         return  false;

        return useropt.flatMap(user->
            prodOpt.map(product->{
                cartItemRepo.deleteByUserAndProduct(user,product);
                return true;
            })
        ).orElse(false);

                      
        //// second and simple workling approch 
        // int deleteRow=cartItemRepo.deleteCartItem(user_id,product_id);
        // if(deleteRow>0)
        // {
        //     return  true;
        // }
        // else return false;

     }
    public List<CartItem> getUserCart(Long userId) 
    {
           User user = userRepo.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
            return cartItemRepo.findByUser(user);

    }
}   

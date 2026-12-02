package com.app.Ecom_application.Repositories;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.app.Ecom_application.Enities.CartItem;
import com.app.Ecom_application.Enities.Product;
import com.app.Ecom_application.Enities.User;
public interface CartItemRepository extends JpaRepository<CartItem,Long>
{
    CartItem findByUser_IdAndProduct_Id(Long userId, Long productId);

    void deleteByUserAndProduct(User user, Product product);// here we are getting some error to create this methodn we will look later 

    @Modifying 
    @Query("delete from CartItem c where c.user.id=:userId and c.product.id=:productId")
    int deleteCartItem(
            @Param("userId") Long userId,
            @Param("productId") Long productId);

    List<CartItem> findByUser(User user);
}

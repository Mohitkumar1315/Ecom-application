package com.app.Ecom_application.Repositories;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.*;
import com.app.Ecom_application.Enities.Product;

import jakarta.persistence.LockModeType;
public interface ProductRepository extends JpaRepository<Product,Long>
{
    @Query("select p from EcomProduct p where p.stockQuantity>0 and p.isActive=true and LOWER(p.name) like LOWER(CONCAT('%',:keyword ,'%'))")
    List<Product> serachProducts(@Param("keyword") String keyword);
    List<Product> findByisActiveTrue();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM EcomProduct p WHERE p.id = :productId")
      Optional<Product> findByIdForUpdate(@Param("productId") Long productId);
}
    
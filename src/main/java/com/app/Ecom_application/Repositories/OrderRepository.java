package com.app.Ecom_application.Repositories;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.app.Ecom_application.Enities.Order;
public interface OrderRepository  extends JpaRepository<Order,Long>
{
        List<Order> findByUser_IdOrderByCreateATimeDesc(Long userId);
}

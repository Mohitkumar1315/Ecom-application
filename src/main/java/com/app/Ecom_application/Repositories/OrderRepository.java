package com.app.Ecom_application.Repositories;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.app.Ecom_application.Enities.Order;
public interface OrderRepository  extends JpaRepository<Order,Long>
{
        List<Order> findByUser_IdOrderByCreateATimeDesc(Long userId);

        Optional<Order> findByIdAndUser_Id(Long orderId, Long userId);
}

package com.app.Ecom_application.Repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.app.Ecom_application.Enities.OrderStatusHistory;

public interface OrderStatusHistoryRepository extends  JpaRepository<OrderStatusHistory,Long>
{
    List<OrderStatusHistory> findByOrder_IdOrderByChangeAtAsc(Long orderId);
        
}

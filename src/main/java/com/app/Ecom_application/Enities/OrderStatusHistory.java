package com.app.Ecom_application.Enities;

import java.time.LocalDateTime;

import org.hibernate.annotations.ManyToAny;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "order_status_history")
@Data
public class OrderStatusHistory {

    @Id
    @GeneratedValue(strategy =GenerationType.IDENTITY)
    private Long id ;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name ="order_id",nullable=false)
    private Order order;
    @Column(nullable = false)
    private LocalDateTime changeAt;
    @Enumerated(EnumType.STRING)
    //@Column(nullable = false)
    private OrderStatus oldStatus;
     @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus newStatus;
    @Column(length = 500)
    private String remark;
}

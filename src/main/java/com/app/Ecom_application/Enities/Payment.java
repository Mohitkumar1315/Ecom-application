package com.app.Ecom_application.Enities;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "payments")
public class Payment 
{
 @Id
 @GeneratedValue(strategy = GenerationType.IDENTITY)
 private Long id;
 @ManyToOne(fetch = FetchType.LAZY)
 @JoinColumn(name = "order_id",nullable = false)
 private Order order;
 @Column(unique = true)
 private String razorpayPaymentId;
 @Column(unique = true)
 private String razorpayOrderId;
 @Column(nullable = false,precision = 10,scale = 2)
 private BigDecimal amount;
 @Enumerated(EnumType.STRING)
 @Column(nullable = false)
 private PaymentStatus paymentStatus;
 private LocalDateTime crDateTime;
 private LocalDateTime updatedAt;

 @PrePersist
 protected void onCreate()
 {
    crDateTime=LocalDateTime.now();
 }
@PreUpdate
protected  void onUpdate()
{
    updatedAt=LocalDateTime.now();
}
}

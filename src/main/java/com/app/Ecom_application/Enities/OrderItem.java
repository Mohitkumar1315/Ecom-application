package com.app.Ecom_application.Enities;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;
import lombok.NoArgsConstructor;
@Entity 
@Data 
@NoArgsConstructor 
public class OrderItem 
{
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id ;
    @ManyToOne 
    @JoinColumn(name="product_id" , nullable=false)
    private Product product;
    @ManyToOne
    @JoinColumn (name = "order_id", nullable = false)
    private Order order;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;
    private Long productQuantity;
    private LocalDateTime creatDate;
    private LocalDateTime upDateTime;
}

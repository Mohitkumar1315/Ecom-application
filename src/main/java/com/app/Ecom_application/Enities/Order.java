package com.app.Ecom_application.Enities;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import jakarta.persistence.EnumType;
import lombok.NoArgsConstructor;
@Entity 
@Data 
@NoArgsConstructor 
@Table (name = "Orders")
public class Order 
{
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn (name = "user_id", nullable = false)
    private User user;
    private BigDecimal totalAmount;
    @Enumerated(EnumType.STRING)
    private OrderStatus status= OrderStatus.PENDING;
    @OneToMany(mappedBy = "order",
           cascade = CascadeType.ALL,
           orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();
    private LocalDateTime createATime;
    private LocalDateTime upDateTime;
    @Column(length = 500)
    private String cancellationReason;
    private LocalDateTime cancelledAt;
    public void addOrderItem(OrderItem orderItem) 
    {
    orderItems.add(orderItem);
    orderItem.setOrder(this);
    }
}

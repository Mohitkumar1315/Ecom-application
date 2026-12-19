package com.app.Ecom_application.Repositories;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import com.app.Ecom_application.Enities.Payment;


public interface PaymentRepository extends JpaRepository<Payment,Long>
{
      Optional<Payment> findByRazorpayOrderId(String razorpayOrderId);
     Optional<Payment> findByRazorpayPaymentId(String razorpayPaymentId);
}

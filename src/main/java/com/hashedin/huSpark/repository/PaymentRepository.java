package com.hashedin.huSpark.repository;

import com.hashedin.huSpark.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}

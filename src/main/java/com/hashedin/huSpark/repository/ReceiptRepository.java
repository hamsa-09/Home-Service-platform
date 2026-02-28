package com.hashedin.huSpark.repository;

import com.hashedin.huSpark.model.Receipt;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReceiptRepository extends JpaRepository<Receipt, Long> {
    Receipt findByBookingId(Long bookingId);
}

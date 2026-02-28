package com.hashedin.huSpark.service;

import com.hashedin.huSpark.dto.PaymentDto;
import com.hashedin.huSpark.dto.PaymentRequest;
import com.hashedin.huSpark.dto.PaymentConfirmRequest;
import com.hashedin.huSpark.dto.ReceiptDto;

public interface PaymentService {
    PaymentDto createPayment(PaymentRequest req);
    PaymentDto getPayment(Long id);
    PaymentDto confirmPayment(Long id, PaymentConfirmRequest req);
    ReceiptDto getReceiptByBooking(Long bookingId);
}

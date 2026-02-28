package com.hashedin.huSpark.service.impl;

import com.hashedin.huSpark.dto.PaymentConfirmRequest;
import com.hashedin.huSpark.dto.PaymentDto;
import com.hashedin.huSpark.dto.PaymentRequest;
import com.hashedin.huSpark.dto.ReceiptDto;
import com.hashedin.huSpark.model.Booking;
import com.hashedin.huSpark.model.Payment;
import com.hashedin.huSpark.model.Receipt;
import com.hashedin.huSpark.repository.BookingRepository;
import com.hashedin.huSpark.repository.PaymentRepository;
import com.hashedin.huSpark.repository.ReceiptRepository;
import com.hashedin.huSpark.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class PaymentServiceImpl implements PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentServiceImpl.class);

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final ReceiptRepository receiptRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository, BookingRepository bookingRepository, ReceiptRepository receiptRepository) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.receiptRepository = receiptRepository;
    }

    @Override
    public PaymentDto createPayment(PaymentRequest req) {
        log.debug("Creating payment for booking {} amount={}", req.getBookingId(), req.getAmount());
        Booking booking = bookingRepository.findById(req.getBookingId()).orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        Payment p = new Payment();
        p.setBooking(booking);
        p.setAmount(req.getAmount());
        p.setCurrency(req.getCurrency() == null ? "INR" : req.getCurrency());
        p.setMethod(req.getMethod());
        p.setStatus("PENDING");
        Payment saved = paymentRepository.save(p);

        return toDto(saved);
    }

    @Override
    public PaymentDto getPayment(Long id) {
        Payment p = paymentRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Payment not found"));
        return toDto(p);
    }

    @Override
    public PaymentDto confirmPayment(Long id, PaymentConfirmRequest req) {
        Payment p = paymentRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Payment not found"));
        String outcome = req.getOutcome();
        if ("SUCCEEDED".equalsIgnoreCase(outcome)) {
            p.setStatus("SUCCEEDED");
            p.setProviderReference(req.getProviderReference());
            paymentRepository.save(p);
            // update booking status to CONFIRMED
            Booking b = p.getBooking();
            b.setStatus("CONFIRMED");
            bookingRepository.save(b);

            // generate a simple receipt
            Receipt r = new Receipt();
            r.setBooking(b);
            r.setPayment(p);
            r.setTotal(p.getAmount() != null ? p.getAmount() : BigDecimal.ZERO);
            r.setReceiptNumber("RCPT-" + p.getId());
            receiptRepository.save(r);
        } else if ("FAILED".equalsIgnoreCase(outcome)) {
            p.setStatus("FAILED");
            p.setProviderReference(req.getProviderReference());
            paymentRepository.save(p);
        } else {
            throw new IllegalArgumentException("Invalid outcome");
        }
        return toDto(p);
    }

    public ReceiptDto getReceiptByBooking(Long bookingId) {
        Receipt r = receiptRepository.findByBookingId(bookingId);
        if (r == null) throw new IllegalArgumentException("Receipt not found");
        ReceiptDto dto = new ReceiptDto();
        dto.setId(r.getId());
        dto.setBookingId(r.getBooking() != null ? r.getBooking().getId() : null);
        dto.setPaymentId(r.getPayment() != null ? r.getPayment().getId() : null);
        dto.setReceiptNumber(r.getReceiptNumber());
        dto.setTotal(r.getTotal());
        dto.setIssuedAt(r.getIssuedAt());
        return dto;
    }

    private PaymentDto toDto(Payment p) {
        PaymentDto dto = new PaymentDto();
        dto.setId(p.getId());
        dto.setBookingId(p.getBooking() != null ? p.getBooking().getId() : null);
        dto.setAmount(p.getAmount());
        dto.setCurrency(p.getCurrency());
        dto.setStatus(p.getStatus());
        dto.setProviderReference(p.getProviderReference());
        dto.setCreatedAt(p.getCreatedAt());
        return dto;
    }
}

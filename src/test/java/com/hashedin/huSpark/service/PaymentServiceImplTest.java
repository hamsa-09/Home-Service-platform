package com.hashedin.huSpark.service;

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
import com.hashedin.huSpark.service.impl.PaymentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

class PaymentServiceImplTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private ReceiptRepository receiptRepository;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createPayment_createsPendingPayment() {
        Booking booking = new Booking();
        booking.setId(1L);
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> {
            Payment p = i.getArgument(0);
            p.setId(5L);
            return p;
        });

        PaymentRequest req = new PaymentRequest();
        req.setBookingId(1L);
        req.setAmount(new BigDecimal("250"));
        req.setCurrency("INR");
        req.setMethod("CARD");

        PaymentDto dto = paymentService.createPayment(req);
        assertNotNull(dto);
        assertEquals(5L, dto.getId());
        assertEquals("PENDING", dto.getStatus());
        assertEquals(new BigDecimal("250"), dto.getAmount());
        verify(paymentRepository, times(1)).save(any(Payment.class));
    }

    @Test
    void confirmPayment_succeeds_generatesReceiptAndConfirmsBooking() {
        Booking booking = new Booking();
        booking.setId(2L);

        Payment p = new Payment();
        p.setId(7L);
        p.setBooking(booking);
        p.setAmount(new BigDecimal("300"));
        p.setStatus("PENDING");

        when(paymentRepository.findById(7L)).thenReturn(Optional.of(p));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArgument(0));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(i -> i.getArgument(0));

        // Prepare a receipt instance that will be returned by save and by findByBookingId
        Receipt savedReceipt = new Receipt();
        savedReceipt.setId(11L);
        savedReceipt.setBooking(booking);
        savedReceipt.setPayment(p);
        savedReceipt.setTotal(p.getAmount());

        when(receiptRepository.save(any(Receipt.class))).thenReturn(savedReceipt);
        when(receiptRepository.findByBookingId(2L)).thenReturn(savedReceipt);

        PaymentConfirmRequest req = new PaymentConfirmRequest();
        req.setOutcome("SUCCEEDED");
        req.setProviderReference("REF-1");

        PaymentDto result = paymentService.confirmPayment(7L, req);
        assertEquals("SUCCEEDED", result.getStatus());
        verify(paymentRepository, times(1)).save(any(Payment.class));
        verify(bookingRepository, times(1)).save(any(Booking.class));
        verify(receiptRepository, times(1)).save(any(Receipt.class));

        // verify receipt fetch works
        ReceiptDto rdto = paymentService.getReceiptByBooking(2L);
        assertEquals(11L, rdto.getId());
        assertEquals(new BigDecimal("300"), rdto.getTotal());
    }
}

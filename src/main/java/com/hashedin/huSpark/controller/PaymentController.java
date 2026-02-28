package com.hashedin.huSpark.controller;

import com.hashedin.huSpark.dto.PaymentConfirmRequest;
import com.hashedin.huSpark.dto.PaymentDto;
import com.hashedin.huSpark.dto.PaymentRequest;
import com.hashedin.huSpark.service.PaymentService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Customer payment endpoints
 */
@RestController
@RequestMapping("/customer/payments")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PaymentDto> createPayment(@Valid @RequestBody PaymentRequest req) {
        log.debug("POST /customer/payments bookingId={}", req.getBookingId());
        PaymentDto dto = paymentService.createPayment(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping("/{paymentId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PaymentDto> getPayment(@PathVariable Long paymentId) {
        log.debug("GET /customer/payments/{}", paymentId);
        return ResponseEntity.ok(paymentService.getPayment(paymentId));
    }

    @PostMapping("/{paymentId}/confirm")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PaymentDto> confirmPayment(@PathVariable Long paymentId, @Valid @RequestBody PaymentConfirmRequest req) {
        log.debug("POST /customer/payments/{}/confirm outcome={}", paymentId, req.getOutcome());
        PaymentDto dto = paymentService.confirmPayment(paymentId, req);
        return ResponseEntity.ok(dto);
    }
}

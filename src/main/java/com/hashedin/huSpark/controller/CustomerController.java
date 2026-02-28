package com.hashedin.huSpark.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hashedin.huSpark.dto.AddressDto;
import com.hashedin.huSpark.dto.BookingDto;
import com.hashedin.huSpark.dto.BookingRequest;
import com.hashedin.huSpark.dto.ReceiptDto;
import com.hashedin.huSpark.service.CustomerService;
import com.hashedin.huSpark.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

/**
 * Customer-facing endpoints for profile, addresses and bookings.
 */
@RestController
@RequestMapping("/customer")
public class CustomerController {

    private static final Logger log = LoggerFactory.getLogger(CustomerController.class);

    private final CustomerService customerService;
    private final PaymentService paymentService;
    private final ObjectMapper mapper;

    public CustomerController(CustomerService customerService, PaymentService paymentService, ObjectMapper mapper) {
        this.customerService = customerService;
        this.paymentService = paymentService;
        this.mapper = mapper;
    }

    @GetMapping("/profile")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> getProfile(Principal principal) {
        log.debug("GET /customer/profile for {}", principal.getName());
        return ResponseEntity.ok(customerService.getProfile(principal));
    }

    @PatchMapping("/profile")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> patchProfile(Principal principal, @RequestBody(required = false) Object payload) {
        log.debug("PATCH /customer/profile for {}", principal.getName());
        // Expect a ProfileDto payload for partial updates
        com.hashedin.huSpark.dto.ProfileDto p = mapper.convertValue(payload, com.hashedin.huSpark.dto.ProfileDto.class);
        customerService.updateProfile(principal, p);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/addresses")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> listAddresses(Principal principal) {
        log.debug("GET /customer/addresses for {}", principal.getName());
        return ResponseEntity.ok(customerService.listAddresses(principal));
    }

    @PostMapping("/addresses")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> createAddress(Principal principal, @RequestBody AddressDto dto) {
        log.debug("POST /customer/addresses for {}", principal.getName());
        AddressDto created = customerService.createAddress(principal, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/bookings")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> createBooking(Principal principal, @RequestBody BookingRequest req) {
        log.debug("POST /customer/bookings for {}", principal.getName());
        BookingDto created = customerService.createBooking(principal, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/bookings")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Page<BookingDto>> listBookings(Principal principal,
                                                         @RequestParam(defaultValue = "0") int page,
                                                         @RequestParam(defaultValue = "10") int size) {
        log.debug("GET /customer/bookings for {}", principal.getName());
        Page<BookingDto> result = customerService.listBookings(principal, PageRequest.of(page, size));
        return ResponseEntity.ok(result);
    }

    @GetMapping("/bookings/{bookingId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> getBooking(Principal principal, @PathVariable Long bookingId) {
        log.debug("GET /customer/bookings/{} for {}", bookingId, principal.getName());
        BookingDto dto = customerService.getBooking(principal, bookingId);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/bookings/{bookingId}/receipt")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ReceiptDto> getReceipt(Principal principal, @PathVariable Long bookingId) {
        log.debug("GET /customer/bookings/{}/receipt for {}", bookingId, principal.getName());
        ReceiptDto receipt = paymentService.getReceiptByBooking(bookingId);
        return ResponseEntity.ok(receipt);
    }
}

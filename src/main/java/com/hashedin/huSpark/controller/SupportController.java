package com.hashedin.huSpark.controller;

import com.hashedin.huSpark.dto.RatingRequest;
import com.hashedin.huSpark.dto.TicketRequest;
import com.hashedin.huSpark.service.SupportService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

/**
 * Endpoints for ratings and support tickets for customers
 */
@RestController
@RequestMapping("/customer")
public class SupportController {

    private static final Logger log = LoggerFactory.getLogger(SupportController.class);

    private final SupportService supportService;

    public SupportController(SupportService supportService) {
        this.supportService = supportService;
    }

    @PostMapping("/bookings/{bookingId}/rating")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Void> addRating(@PathVariable Long bookingId, @Valid @RequestBody RatingRequest req, Principal principal) {
        log.debug("POST /customer/bookings/{}/rating by {}", bookingId, principal.getName());
        supportService.createRating(bookingId, req);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/tickets")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Void> openTicket(@Valid @RequestBody TicketRequest req, Principal principal) {
        log.debug("POST /customer/tickets by {}", principal.getName());
        Long id = supportService.createTicket(principal.getName(), req);
        return ResponseEntity.status(201).header("Location", "/customer/tickets/" + id).build();
    }
}

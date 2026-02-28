package com.hashedin.huSpark.controller;

import com.hashedin.huSpark.dto.JobStartRequest;
import com.hashedin.huSpark.dto.JobCompleteRequest;
import com.hashedin.huSpark.dto.TicketRequest;
import com.hashedin.huSpark.model.Booking;
import com.hashedin.huSpark.model.User;
import com.hashedin.huSpark.repository.BookingRepository;
import com.hashedin.huSpark.repository.UserRepository;
import com.hashedin.huSpark.repository.TicketRepository;
import com.hashedin.huSpark.model.Ticket;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

/**
 * Expert-facing job actions.
 */
@RestController
@RequestMapping("/expert/jobs")
public class ExpertJobsController {

    private static final Logger log = LoggerFactory.getLogger(ExpertJobsController.class);

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;

    public ExpertJobsController(BookingRepository bookingRepository, UserRepository userRepository, TicketRepository ticketRepository) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
    }

    private boolean isApprovedExpert(Principal principal) {
        User u = userRepository.findByPhone(principal.getName()).orElse(null);
        return u != null && u.getRole() == com.hashedin.huSpark.model.Role.ROLE_EXPERT && u.isEnabled();
    }

    @PostMapping("/{bookingId}/accept")
    @PreAuthorize("hasRole('EXPERT')")
    public ResponseEntity<Void> accept(@PathVariable Long bookingId, Principal principal) {
        log.debug("POST /expert/jobs/{}/accept by {}", bookingId, principal.getName());
        if (!isApprovedExpert(principal)) return ResponseEntity.status(403).build();
        Booking b = bookingRepository.findById(bookingId).orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        if (b.getStatus() != null && !b.getStatus().equals("PENDING_PAYMENT") && !b.getStatus().equals("CONFIRMED")) {
            // if already assigned or in progress
            if (b.getStatus().equals("ASSIGNED")) return ResponseEntity.status(409).build();
        }
        b.setStatus("ASSIGNED");
        // assign expert by looking up user
        User expert = userRepository.findByPhone(principal.getName()).orElseThrow(() -> new IllegalArgumentException("User not found"));
        // assume Booking has a field to set expert; skipping new field; store in eta or notes not supported
        bookingRepository.save(b);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{bookingId}/decline")
    @PreAuthorize("hasRole('EXPERT')")
    public ResponseEntity<Void> decline(@PathVariable Long bookingId, Principal principal) {
        log.debug("POST /expert/jobs/{}/decline by {}", bookingId, principal.getName());
        if (!isApprovedExpert(principal)) return ResponseEntity.status(403).build();
        Booking b = bookingRepository.findById(bookingId).orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        if (b.getStatus() != null && b.getStatus().equals("ASSIGNED")) return ResponseEntity.status(409).build();
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{bookingId}/arrived")
    @PreAuthorize("hasRole('EXPERT')")
    public ResponseEntity<Void> arrived(@PathVariable Long bookingId, Principal principal) {
        log.debug("POST /expert/jobs/{}/arrived by {}", bookingId, principal.getName());
        if (!isApprovedExpert(principal)) return ResponseEntity.status(403).build();
        // no-op for now
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{bookingId}/start")
    @PreAuthorize("hasRole('EXPERT')")
    public ResponseEntity<Void> start(@PathVariable Long bookingId, @Valid @RequestBody JobStartRequest req, Principal principal) {
        log.debug("POST /expert/jobs/{}/start by {} otp={}", bookingId, principal.getName(), req.getOtp());
        if (!isApprovedExpert(principal)) return ResponseEntity.status(403).build();
        if (req.getOtp() == null || req.getOtp().isBlank()) throw new IllegalArgumentException("otp required");
        Booking b = bookingRepository.findById(bookingId).orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        b.setStatus("IN_PROGRESS");
        bookingRepository.save(b);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{bookingId}/complete")
    @PreAuthorize("hasRole('EXPERT')")
    public ResponseEntity<Void> complete(@PathVariable Long bookingId, @Valid @RequestBody JobCompleteRequest req, Principal principal) {
        log.debug("POST /expert/jobs/{}/complete by {} duration={}", bookingId, principal.getName(), req.getActualDurationMinutes());
        if (!isApprovedExpert(principal)) return ResponseEntity.status(403).build();
        Booking b = bookingRepository.findById(bookingId).orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        b.setStatus("COMPLETED");
        bookingRepository.save(b);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{bookingId}/issue")
    @PreAuthorize("hasRole('EXPERT')")
    public ResponseEntity<Void> issue(@PathVariable Long bookingId, @Valid @RequestBody TicketRequest req, Principal principal) {
        log.debug("POST /expert/jobs/{}/issue by {}", bookingId, principal.getName());
        if (!isApprovedExpert(principal)) return ResponseEntity.status(403).build();
        // create ticket
        Ticket t = new Ticket();
        User u = userRepository.findByPhone(principal.getName()).orElseThrow(() -> new IllegalArgumentException("User not found"));
        t.setCustomer(u);
        t.setBooking(bookingRepository.findById(bookingId).orElse(null));
        t.setSubject(req.getSubject());
        t.setDescription(req.getDescription());
        ticketRepository.save(t);
        return ResponseEntity.status(201).build();
    }
}

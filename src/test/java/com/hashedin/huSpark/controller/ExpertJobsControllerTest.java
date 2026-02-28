package com.hashedin.huSpark.controller;

import com.hashedin.huSpark.dto.JobStartRequest;
import com.hashedin.huSpark.model.Booking;
import com.hashedin.huSpark.model.User;
import com.hashedin.huSpark.repository.BookingRepository;
import com.hashedin.huSpark.repository.TicketRepository;
import com.hashedin.huSpark.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.security.Principal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ExpertJobsControllerTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TicketRepository ticketRepository;

    @InjectMocks
    private ExpertJobsController expertJobsController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void start_withOtp_setsInProgress() {
        Booking b = new Booking();
        b.setId(10L);
        b.setStatus("CONFIRMED");
        when(bookingRepository.findById(anyLong())).thenReturn(Optional.of(b));

        User u = new User();
        u.setPhone("+922222222222");
        u.setRole(com.hashedin.huSpark.model.Role.ROLE_EXPERT);
        u.setEnabled(true);
        when(userRepository.findByPhone(anyString())).thenReturn(Optional.of(u));

        JobStartRequest req = new JobStartRequest();
        req.setOtp("123456");

        Principal principal = () -> "+922222222222";

        ResponseEntity<Void> resp = expertJobsController.start(10L, req, principal);
        assertEquals(HttpStatus.NO_CONTENT, resp.getStatusCode());

        // verify that the booking was saved with updated status
        ArgumentCaptor<Booking> captor = ArgumentCaptor.forClass(Booking.class);
        verify(bookingRepository).save(captor.capture());
        Booking saved = captor.getValue();
        assertEquals("IN_PROGRESS", saved.getStatus());
    }
}

package com.hashedin.huSpark.service.impl;

import com.hashedin.huSpark.dto.RatingRequest;
import com.hashedin.huSpark.dto.TicketRequest;
import com.hashedin.huSpark.model.Booking;
import com.hashedin.huSpark.model.Rating;
import com.hashedin.huSpark.model.Ticket;
import com.hashedin.huSpark.model.User;
import com.hashedin.huSpark.repository.BookingRepository;
import com.hashedin.huSpark.repository.RatingRepository;
import com.hashedin.huSpark.repository.TicketRepository;
import com.hashedin.huSpark.repository.UserRepository;
import com.hashedin.huSpark.service.SupportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SupportServiceImpl implements SupportService {

    private static final Logger log = LoggerFactory.getLogger(SupportServiceImpl.class);

    private final TicketRepository ticketRepository;
    private final RatingRepository ratingRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    public SupportServiceImpl(TicketRepository ticketRepository, RatingRepository ratingRepository, BookingRepository bookingRepository, UserRepository userRepository) {
        this.ticketRepository = ticketRepository;
        this.ratingRepository = ratingRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Long createTicket(String customerPhone, TicketRequest req) {
        log.debug("Creating ticket for customer {} bookingId={}", customerPhone, req.getBookingId());
        User u = userRepository.findByPhone(customerPhone).orElseThrow(() -> new IllegalArgumentException("User not found"));
        Ticket t = new Ticket();
        t.setCustomer(u);
        if (req.getBookingId() != null) {
            Booking b = bookingRepository.findById(req.getBookingId()).orElseThrow(() -> new IllegalArgumentException("Booking not found"));
            t.setBooking(b);
        }
        t.setSubject(req.getSubject());
        t.setDescription(req.getDescription());
        t.setStatus("OPEN");
        Ticket saved = ticketRepository.save(t);
        return saved.getId();
    }

    @Override
    public void createRating(Long bookingId, RatingRequest req) {
        log.debug("Creating rating for booking {} stars={}", bookingId, req.getStars());
        Booking b = bookingRepository.findById(bookingId).orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        Rating r = new Rating();
        r.setBooking(b);
        r.setStars(req.getStars());
        r.setComment(req.getComment());
        ratingRepository.save(r);
    }
}

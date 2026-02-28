package com.hashedin.huSpark.service;

import com.hashedin.huSpark.dto.TicketRequest;
import com.hashedin.huSpark.dto.RatingRequest;

public interface SupportService {
    Long createTicket(String customerPhone, TicketRequest req);
    void createRating(Long bookingId, RatingRequest req);
}

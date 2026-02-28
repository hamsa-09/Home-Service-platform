package com.hashedin.huSpark.repository;

import com.hashedin.huSpark.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

}

package com.devlabs.servicedesk.ticket;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    Optional<Ticket> findByIdAndRequester_UserName(Long id, String username);

    List<Ticket> findAllByRequester_UserNameOrderByCreatedAtDesc(String username);
}

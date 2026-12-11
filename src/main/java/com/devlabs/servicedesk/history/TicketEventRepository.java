package com.devlabs.servicedesk.history;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketEventRepository extends JpaRepository<TicketEvent, Long> {
    List<TicketEvent> findAllByTicket_IdOrderByOccurredAtAsc(Long ticketId);
}

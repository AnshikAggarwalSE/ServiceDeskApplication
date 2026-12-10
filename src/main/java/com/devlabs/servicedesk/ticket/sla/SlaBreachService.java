package com.devlabs.servicedesk.ticket.sla;

import com.devlabs.servicedesk.history.EventType;
import com.devlabs.servicedesk.history.TicketEvent;
import com.devlabs.servicedesk.history.TicketEventRepository;
import com.devlabs.servicedesk.ticket.Ticket;
import com.devlabs.servicedesk.ticket.TicketRepository;
import com.devlabs.servicedesk.ticket.enums.TicketStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class SlaBreachService {

    private static final List<TicketStatus> ACTIVE_STATUSES = List.of(
            TicketStatus.OPEN,
            TicketStatus.IN_PROGRESS,
            TicketStatus.REOPENED
    );

    private final TicketRepository ticketRepository;
    private final TicketEventRepository ticketEventRepository;

    public SlaBreachService(
            TicketRepository ticketRepository,
            TicketEventRepository ticketEventRepository
    ) {
        this.ticketRepository = ticketRepository;
        this.ticketEventRepository = ticketEventRepository;
    }

    @Scheduled(fixedDelay = 60_000)
    @Transactional
    public void recordOverdueTickets() {
        Instant now = Instant.now();
        List<Ticket> overdueTickets =
                ticketRepository.findAllBySlaBreachedFalseAndDueAtBeforeAndStatusInOrderByDueAtAsc(
                        now,
                        ACTIVE_STATUSES
                );

        for (Ticket ticket : overdueTickets) {
            ticket.markSlaBreached(now);
            ticketEventRepository.save(new TicketEvent(
                    ticket,
                    null,
                    EventType.SLA_BREACHED,
                    ticket.getSlaCycle(),
                    "SLA deadline passed while the ticket was still active",
                    now
            ));
        }
    }
}

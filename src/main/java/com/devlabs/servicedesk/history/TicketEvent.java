package com.devlabs.servicedesk.history;

import com.devlabs.servicedesk.identity.UserAccount;
import com.devlabs.servicedesk.ticket.Ticket;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.Instant;

@Entity
@Table(name = "ticket_events")
@Getter
public class TicketEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id")
    private UserAccount actor;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 30)
    private EventType eventType;

    @Column(name = "sla_cycle", nullable = false)
    private int slaCycle;

    @Column(nullable = false, length = 1000)
    private String message;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    protected TicketEvent(){
        //Required By JPA
    }

    public TicketEvent(Ticket ticket, UserAccount actor, EventType eventType, int slaCycle, String message, Instant occurredAt) {
        this.ticket = ticket;
        this.actor = actor;
        this.eventType = eventType;
        this.slaCycle = slaCycle;
        this.message = message;
        this.occurredAt = occurredAt;
    }
}

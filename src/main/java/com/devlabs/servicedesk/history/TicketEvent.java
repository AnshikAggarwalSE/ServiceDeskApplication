package com.devlabs.servicedesk.history;

import com.devlabs.servicedesk.ticket.Ticket;

import java.security.Timestamp;

public class TicketEvent {
    private Long id;

    private Ticket ticketId;

    private EventType eventType;

    private int slaCycle;

    private String message;

    private Timestamp occurredAt;
}

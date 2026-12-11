package com.devlabs.servicedesk.ticket.agent.dto;

import com.devlabs.servicedesk.history.EventType;

import java.time.Instant;

public record TicketEventResponseDTO(
        EventType eventType,
        int slaCycle,
        String actorName,
        String message,
        Instant occurredAt
) {
}

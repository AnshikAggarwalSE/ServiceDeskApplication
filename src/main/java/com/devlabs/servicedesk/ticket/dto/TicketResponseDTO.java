package com.devlabs.servicedesk.ticket.dto;

import com.devlabs.servicedesk.ticket.enums.Priority;
import com.devlabs.servicedesk.ticket.enums.TicketStatus;

import java.time.Instant;

public record TicketResponseDTO(
        Long id,
        String title,
        String description,
        Priority priority,
        TicketStatus status,
        Long requesterId,
        String requesterName,
        Long assigneeId,
        String assigneeName,
        Instant createdAt,
        Instant updatedAt,
        Instant dueAt,
        Instant resolvedAt,
        String resolutionNote,
        int slaCycle,
        boolean slaBreached,
        boolean slaBreachedInCurrentCycle
) {
}

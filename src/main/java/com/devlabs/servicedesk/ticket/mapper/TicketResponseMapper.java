package com.devlabs.servicedesk.ticket.mapper;

import com.devlabs.servicedesk.ticket.Ticket;
import com.devlabs.servicedesk.ticket.dto.TicketResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class TicketResponseMapper {

    public TicketResponseDTO toResponse(Ticket ticket) {
        return new TicketResponseDTO(
                ticket.getId(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getRequester().getId(),
                ticket.getRequester().getDisplayName(),
                ticket.getAssignee() == null ? null : ticket.getAssignee().getId(),
                ticket.getAssignee() == null ? null : ticket.getAssignee().getDisplayName(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt(),
                ticket.getDueAt(),
                ticket.getResolvedAt(),
                ticket.getResolutionNote(),
                ticket.getSlaCycle(),
                ticket.isSlaBreached(),
                ticket.isSlaBreachedInCurrentCycle()
        );
    }
}

package com.devlabs.servicedesk.ticket.agent;

import com.devlabs.servicedesk.ticket.agent.dto.ResolutionNoteRequestDTO;
import com.devlabs.servicedesk.ticket.agent.dto.TicketEventResponseDTO;
import com.devlabs.servicedesk.ticket.dto.TicketResponseDTO;

import java.util.List;

public interface TicketAgentService {

    List<TicketResponseDTO> getUnassignedTickets(String username);

    List<TicketResponseDTO> getMyTickets(String username);

    List<TicketResponseDTO> getMyClaimedTickets(String username);

    List<TicketResponseDTO> getMyResolvedTickets(String username);

    List<TicketEventResponseDTO> getTicketHistory(Long ticketId, String username);

    TicketResponseDTO claimTicket(Long ticketId, String username);

    TicketResponseDTO resolveTicket(Long ticketId, String username, ResolutionNoteRequestDTO request);
}

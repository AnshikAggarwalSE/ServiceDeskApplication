package com.devlabs.servicedesk.ticket.manager;

import com.devlabs.servicedesk.ticket.dto.TicketResponseDTO;

import java.util.List;

public interface ManagerTicketService {

    List<TicketResponseDTO> getAllTickets(String username);

    List<TicketResponseDTO> getSlaBreachedTickets(String username);

    TicketResponseDTO reopenBreachedTicket(Long ticketId, String username);
}

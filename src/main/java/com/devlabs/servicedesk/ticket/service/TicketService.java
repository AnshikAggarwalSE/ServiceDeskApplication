package com.devlabs.servicedesk.ticket.service;

import com.devlabs.servicedesk.ticket.dto.TicketRequestDTO;
import com.devlabs.servicedesk.ticket.dto.TicketResponseDTO;

import java.util.List;

public interface TicketService {

    TicketResponseDTO createTicket(TicketRequestDTO ticketRequestDTO, String username);

    TicketResponseDTO getTicket(Long ticketId, String username);

    List<TicketResponseDTO> getAllTickets(String username);

    TicketResponseDTO reopenTicket(Long ticketId, String username);
}

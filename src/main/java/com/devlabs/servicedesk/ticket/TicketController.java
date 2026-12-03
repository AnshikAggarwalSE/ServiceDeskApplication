package com.devlabs.servicedesk.ticket;

import com.devlabs.servicedesk.ticket.dto.TicketRequestDTO;
import com.devlabs.servicedesk.ticket.dto.TicketResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    TicketService ticketService;
    //create new ticket
    @PostMapping
    public ResponseEntity<TicketResponseDTO> createTicket(@Valid @RequestBody TicketRequestDTO ticketRequestDTO) {
        //call service
        TicketResponseDTO ticketResponseDTO = ticketService.createTicket(ticketRequestDTO);
        //return response
        return ResponseEntity.status(201).body(ticketResponseDTO);
    }

}

package com.devlabs.servicedesk.ticket;

import com.devlabs.servicedesk.ticket.service.TicketService;
import com.devlabs.servicedesk.ticket.dto.TicketRequestDTO;
import com.devlabs.servicedesk.ticket.dto.TicketResponseDTO;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
//This is for Ticket creation Employee side lifecycle where Ticket from employee can be created new --OPEN --Reopen
public class TicketController {

    private final TicketService ticketService;
    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    //create new ticket
    @PostMapping
    public ResponseEntity<TicketResponseDTO> createTicket(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody TicketRequestDTO ticketRequestDTO) {
        //call service
        TicketResponseDTO ticketResponseDTO = ticketService.createTicket(ticketRequestDTO, jwt.getSubject());
        //return response
        return ResponseEntity.status(201).body(ticketResponseDTO);
    }

    @GetMapping("/{id}")
    public TicketResponseDTO getTicket(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return ticketService.getTicket(id, jwt.getSubject());
    }

    @GetMapping
    public List<TicketResponseDTO> getAllTickets(@AuthenticationPrincipal Jwt jwt){
        return ticketService.getAllTickets(jwt.getSubject());
        //jwt.getSubject() returns the authenticated username like Sonal1234 , so that service can check that the requested ticket belongs to logged-in employee
    }

    //Update the existing ticket with REOPEN status ---sla++
    @PatchMapping("/{id}/reopen")
    public TicketResponseDTO reopenTicket(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id
    ) {
        return ticketService.reopenTicket(id, jwt.getSubject());
    }
}

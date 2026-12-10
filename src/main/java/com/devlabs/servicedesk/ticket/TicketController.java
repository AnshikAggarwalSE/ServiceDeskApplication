package com.devlabs.servicedesk.ticket;

import com.devlabs.servicedesk.ticket.service.TicketService;
import com.devlabs.servicedesk.ticket.dto.TicketRequestDTO;
import com.devlabs.servicedesk.ticket.dto.TicketResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;
    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    //create new ticket
    @PostMapping
    public ResponseEntity<TicketResponseDTO> createTicket(
            @RequestHeader("demo-username") String username,@Valid @RequestBody TicketRequestDTO ticketRequestDTO) {
        //call service
        TicketResponseDTO ticketResponseDTO = ticketService.createTicket(ticketRequestDTO, username);
        //return response
        return ResponseEntity.status(201).body(ticketResponseDTO);
    }

    @GetMapping("/{id}")
    public TicketResponseDTO getTicket(@RequestHeader("demo-username") String username, @PathVariable Long id) {
        return ticketService.getTicket(id, username);
    }

    @GetMapping
    public List<TicketResponseDTO> getAllTickets(@RequestHeader("demo-username") String username){
        return ticketService.getAllTickets(username);
    }
}

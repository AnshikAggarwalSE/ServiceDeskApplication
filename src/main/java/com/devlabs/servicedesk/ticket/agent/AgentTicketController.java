package com.devlabs.servicedesk.ticket.agent;

import com.devlabs.servicedesk.ticket.agent.dto.ResolutionNoteRequestDTO;
import com.devlabs.servicedesk.ticket.dto.TicketResponseDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agent/tickets")
public class AgentTicketController {

    private final TicketAgentService ticketAgentService;
    public AgentTicketController(TicketAgentService ticketAgentService)
    {
        this.ticketAgentService = ticketAgentService;
    }

    // Ravi asks for tickets that are OPEN and not assigned to anyone.
    // The service must verify that the demo username belongs to an AGENT.
    @GetMapping("/unassigned")
    public List<TicketResponseDTO> getUnassignedTickets(@RequestHeader("demo-username") String username){
        return ticketAgentService.getUnassignedTickets(username);
    }

    // Ravi claims one ticket. The service should assign Ravi, change status
    // from OPEN to IN_PROGRESS, save a CLAIMED event, and return the updated ticket.
    @PatchMapping("/{ticketId}/claim")
    public TicketResponseDTO claimTicket(
            @RequestHeader("demo-username") String username,
            @PathVariable Long ticketId
    ){
        return ticketAgentService.claimTicket(ticketId, username);
    }

    // Ravi resolves a ticket. The note comes in the request body.
    // The service should check the ticket is IN_PROGRESS, set RESOLVED,
    // save the note, and record a RESOLVED event.
    @PatchMapping("/{ticketId}/resolve")
    public TicketResponseDTO resolveTicket(
            @RequestHeader("demo-username") String username,
            @PathVariable Long ticketId,
            @Valid @RequestBody ResolutionNoteRequestDTO request
    ){
        return ticketAgentService.resolveTicket(ticketId, username, request);
    }

}

package com.devlabs.servicedesk.ticket.agent;

import com.devlabs.servicedesk.ticket.agent.dto.ResolutionNoteRequestDTO;
import com.devlabs.servicedesk.ticket.agent.dto.TicketEventResponseDTO;
import com.devlabs.servicedesk.ticket.dto.TicketResponseDTO;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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
    public List<TicketResponseDTO> getUnassignedTickets(@AuthenticationPrincipal Jwt jwt){
        return ticketAgentService.getUnassignedTickets(jwt.getSubject());
    }

    @GetMapping("/mine")
    public List<TicketResponseDTO> getMyTickets(@AuthenticationPrincipal Jwt jwt) {
        return ticketAgentService.getMyTickets(jwt.getSubject());
    }

    @GetMapping("/mine/claim")
    public List<TicketResponseDTO> getMyClaimedTickets(@AuthenticationPrincipal Jwt jwt) {
        return ticketAgentService.getMyClaimedTickets(jwt.getSubject());
    }

    @GetMapping("/mine/resolve")
    public List<TicketResponseDTO> getMyResolvedTickets(@AuthenticationPrincipal Jwt jwt) {
        return ticketAgentService.getMyResolvedTickets(jwt.getSubject());
    }

    @GetMapping("/{ticketId}/history")
    public List<TicketEventResponseDTO> getTicketHistory(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long ticketId
    ) {
        return ticketAgentService.getTicketHistory(ticketId, jwt.getSubject());
    }

    // Ravi claims one ticket. The service should assign Ravi, change status
    // from OPEN to IN_PROGRESS, save a CLAIMED event, and return the updated ticket.
    @PatchMapping("/{ticketId}/claim")
    public TicketResponseDTO claimTicket(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long ticketId
    ){
        return ticketAgentService.claimTicket(ticketId, jwt.getSubject());
    }

    // Ravi resolves a ticket. The note comes in the request body.
    // The service should check the ticket is IN_PROGRESS, set RESOLVED,
    // save the note, and record a RESOLVED event.
    @PatchMapping("/{ticketId}/resolve")
    public TicketResponseDTO resolveTicket(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long ticketId,
            @Valid @RequestBody ResolutionNoteRequestDTO request
    ){
        return ticketAgentService.resolveTicket(ticketId, jwt.getSubject(), request);
    }

}

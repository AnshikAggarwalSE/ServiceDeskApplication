package com.devlabs.servicedesk.ticket.manager;

import com.devlabs.servicedesk.ticket.dto.TicketResponseDTO;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/manager/tickets")
public class ManagerTicketController {

    private final ManagerTicketService managerTicketService;

    public ManagerTicketController(ManagerTicketService managerTicketService) {
        this.managerTicketService = managerTicketService;
    }

    @GetMapping
    public List<TicketResponseDTO> getAllTickets(
            @AuthenticationPrincipal Jwt jwt
    ) {
        return managerTicketService.getAllTickets(jwt.getSubject());
    }

    @GetMapping("/sla-breached")
    public List<TicketResponseDTO> getSlaBreachedTickets(
            @AuthenticationPrincipal Jwt jwt
    ) {
        return managerTicketService.getSlaBreachedTickets(jwt.getSubject());
    }

    @PatchMapping("/{ticketId}/reopen")
    public TicketResponseDTO reopenBreachedTicket(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long ticketId
    ) {
        return managerTicketService.reopenBreachedTicket(ticketId, jwt.getSubject());
    }
}

package com.devlabs.servicedesk.ticket.manager;

import com.devlabs.servicedesk.ticket.dto.TicketResponseDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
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
            @RequestHeader("demo-username") String username
    ) {
        return managerTicketService.getAllTickets(username);
    }

    @GetMapping("/sla-breached")
    public List<TicketResponseDTO> getSlaBreachedTickets(
            @RequestHeader("demo-username") String username
    ) {
        return managerTicketService.getSlaBreachedTickets(username);
    }
}

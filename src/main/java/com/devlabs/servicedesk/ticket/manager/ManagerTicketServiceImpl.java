package com.devlabs.servicedesk.ticket.manager;

import com.devlabs.servicedesk.identity.Role;
import com.devlabs.servicedesk.identity.UserAccount;
import com.devlabs.servicedesk.identity.UserAccountRepository;
import com.devlabs.servicedesk.ticket.Ticket;
import com.devlabs.servicedesk.ticket.TicketRepository;
import com.devlabs.servicedesk.ticket.dto.TicketResponseDTO;
import com.devlabs.servicedesk.ticket.mapper.TicketResponseMapper;
import com.devlabs.servicedesk.ticket.sla.SlaBreachService;
import com.devlabs.servicedesk.ticket.sla.SlaPolicy;
import com.devlabs.servicedesk.history.EventType;
import com.devlabs.servicedesk.history.TicketEvent;
import com.devlabs.servicedesk.history.TicketEventRepository;
import com.devlabs.servicedesk.ticket.enums.TicketStatus;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class ManagerTicketServiceImpl implements ManagerTicketService {

    private final TicketRepository ticketRepository;
    private final UserAccountRepository userAccountRepository;
    private final SlaBreachService slaBreachService;
    private final TicketResponseMapper ticketResponseMapper;
    private final TicketEventRepository ticketEventRepository;
    private final SlaPolicy slaPolicy;

    public ManagerTicketServiceImpl(
            TicketRepository ticketRepository,
            UserAccountRepository userAccountRepository,
            SlaBreachService slaBreachService,
            TicketResponseMapper ticketResponseMapper,
            TicketEventRepository ticketEventRepository,
            SlaPolicy slaPolicy
    ) {
        this.ticketRepository = ticketRepository;
        this.userAccountRepository = userAccountRepository;
        this.slaBreachService = slaBreachService;
        this.ticketResponseMapper = ticketResponseMapper;
        this.ticketEventRepository = ticketEventRepository;
        this.slaPolicy = slaPolicy;
    }

    @Override
    @Transactional
    public List<TicketResponseDTO> getAllTickets(String username) {
        validateManager(username);
        slaBreachService.recordOverdueTickets();

        return ticketRepository.findAll()
                .stream()
                .map(ticketResponseMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public List<TicketResponseDTO> getSlaBreachedTickets(String username) {
        validateManager(username);
        slaBreachService.recordOverdueTickets();

        return ticketRepository.findAll()
                .stream()
                .filter(Ticket::isSlaBreached)
                .map(ticketResponseMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public TicketResponseDTO reopenBreachedTicket(Long ticketId, String username) {
        UserAccount manager = validateManager(username);
        slaBreachService.recordOverdueTickets();

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ticket not found"
                ));

        if (ticket.getStatus() == TicketStatus.CLOSED
                || !ticket.isSlaBreachedInCurrentCycle()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only a ticket breached in its current SLA cycle can be reopened by a manager"
            );
        }

        Instant now = Instant.now();
        int previousCycle = ticket.getSlaCycle();
        ticket.reopen(now, slaPolicy.durationFor(ticket.getPriority()));
        Ticket savedTicket = ticketRepository.save(ticket);

        ticketEventRepository.save(new TicketEvent(
                savedTicket,
                manager,
                EventType.REOPENED,
                savedTicket.getSlaCycle(),
                "Manager reopened the ticket after an SLA breach in cycle " + previousCycle,
                now
        ));

        return ticketResponseMapper.toResponse(savedTicket);
    }

    //======================================================================
    // HELPER methods ------------------------------------------------------
    //======================================================================
    private UserAccount validateManager(String username) {
        UserAccount user = userAccountRepository.findByUserName(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Manager account not found"
                ));

        if (user.getRole() != Role.MANAGER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only managers can access these ticket views"
            );
        }

        return user;
    }

}

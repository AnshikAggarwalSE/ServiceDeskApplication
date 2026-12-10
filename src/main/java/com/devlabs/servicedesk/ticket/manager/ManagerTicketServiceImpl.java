package com.devlabs.servicedesk.ticket.manager;

import com.devlabs.servicedesk.identity.Role;
import com.devlabs.servicedesk.identity.UserAccount;
import com.devlabs.servicedesk.identity.UserAccountRepository;
import com.devlabs.servicedesk.ticket.Ticket;
import com.devlabs.servicedesk.ticket.TicketRepository;
import com.devlabs.servicedesk.ticket.dto.TicketResponseDTO;
import com.devlabs.servicedesk.ticket.mapper.TicketResponseMapper;
import com.devlabs.servicedesk.ticket.sla.SlaBreachService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ManagerTicketServiceImpl implements ManagerTicketService {

    private final TicketRepository ticketRepository;
    private final UserAccountRepository userAccountRepository;
    private final SlaBreachService slaBreachService;
    private final TicketResponseMapper ticketResponseMapper;

    public ManagerTicketServiceImpl(
            TicketRepository ticketRepository,
            UserAccountRepository userAccountRepository,
            SlaBreachService slaBreachService,
            TicketResponseMapper ticketResponseMapper
    ) {
        this.ticketRepository = ticketRepository;
        this.userAccountRepository = userAccountRepository;
        this.slaBreachService = slaBreachService;
        this.ticketResponseMapper = ticketResponseMapper;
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

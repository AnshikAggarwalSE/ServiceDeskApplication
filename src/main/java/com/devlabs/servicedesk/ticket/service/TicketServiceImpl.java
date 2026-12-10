package com.devlabs.servicedesk.ticket.service;


import com.devlabs.servicedesk.history.EventType;
import com.devlabs.servicedesk.history.TicketEvent;
import com.devlabs.servicedesk.history.TicketEventRepository;
import com.devlabs.servicedesk.identity.Role;
import com.devlabs.servicedesk.identity.UserAccount;
import com.devlabs.servicedesk.identity.UserAccountRepository;
import com.devlabs.servicedesk.ticket.Ticket;
import com.devlabs.servicedesk.ticket.TicketRepository;
import com.devlabs.servicedesk.ticket.dto.TicketRequestDTO;
import com.devlabs.servicedesk.ticket.dto.TicketResponseDTO;
import com.devlabs.servicedesk.ticket.enums.Priority;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final TicketEventRepository eventRepository;
    private final UserAccountRepository userAccountRepository;

    public TicketServiceImpl(
            TicketRepository ticketRepository,
            TicketEventRepository eventRepository,
            UserAccountRepository userAccountRepository
    ) {
        this.ticketRepository = ticketRepository;
        this.eventRepository = eventRepository;
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    @Transactional
    public TicketResponseDTO createTicket(TicketRequestDTO ticketRequestDTO, String username) {

        // 1. Find the employee account for the username from the HTTP header.
        // We need this account to set the ticket's requester (requester_id).
        UserAccount requester = findEmployee(username);

        //Extra validation---removing duplicates
        String normalizedTitle = ticketRequestDTO.title()
                .trim()
                .toLowerCase(java.util.Locale.ROOT);

        boolean duplicate = ticketRepository.existsByRequester_UserNameAndTitleNormalizedAndPriority(
                        username,
                        normalizedTitle,
                        ticketRequestDTO.priority()
                );

        if (duplicate) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You already have a ticket with this title and priority"
            );
        }

        // 2. Capture the creation time once, so the ticket and its event share it.
        Instant now = Instant.now();

        // 3. Calculate the SLA deadline from the requested priority.
        Instant dueAt = now.plus(slaDuration(ticketRequestDTO.priority()));

        // 4. Build a new Ticket entity.
        // The entity constructor sets its initial status to OPEN and SLA cycle to 1.
        Ticket ticket = new Ticket(
                ticketRequestDTO.title(),
                ticketRequestDTO.description(),
                ticketRequestDTO.priority(),
                requester,
                now,
                dueAt
        );

        // 5. Save the ticket. The database generates its ID.
        Ticket savedTicket = ticketRepository.save(ticket);

        // 6. Record the creation in the audit/history table.
        // @Transactional makes the ticket and event save as one operation:
        // if either save fails, both are rolled back.
        TicketEvent createdEvent = new TicketEvent(
                savedTicket,
                requester,
                EventType.CREATED,
                savedTicket.getSlaCycle(),
                "Ticket created",
                now
        );
        eventRepository.save(createdEvent);

        // 7. Convert the saved entity to the response shape returned by the API.
        return toResponse(savedTicket);
    }


    @Override
    @Transactional
    public TicketResponseDTO getTicket(Long ticketId, String username) {
        findEmployee(username);

        Ticket ticket = ticketRepository
                .findByIdAndRequester_UserName(ticketId, username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Ticket not found"
                ));

        return toResponse(ticket);
    }

    @Override
    @Transactional
    public List<TicketResponseDTO> getAllTickets(String username) {
        findEmployee(username);

        return ticketRepository
                .findAllByRequester_UserNameOrderByCreatedAtDesc(username)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    //----------APART FROM CRUD METHODS____HELPER FUNCTIONS-------------------
    /**
     * Finds the employee account identified by the demo username header.
     * This is a local-demo identity check, not secure authentication.
     */
    private UserAccount findEmployee(String username) {
        UserAccount user = userAccountRepository.findByUserName(username).orElseThrow( () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        //these endpoints are intended for employee only
        if(user.getRole() != Role.EMPLOYEE){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only Employee can have access no other Role like agents and managers are allowed");
        }

        // Return the database-loaded account so the ticket can reference it.
        return user;
    }

    private Duration slaDuration(Priority priority) {
        return switch (priority) {
            case HIGH -> Duration.ofHours(2);
            case MEDIUM -> Duration.ofHours(8);
            case LOW -> Duration.ofHours(24);
        };
    }

    private TicketResponseDTO toResponse(Ticket ticket) {
        return new TicketResponseDTO(
                ticket.getId(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getRequester().getId(),
                ticket.getRequester().getDisplayName(),
                ticket.getAssignee() == null ? null : ticket.getAssignee().getId(),
                ticket.getAssignee() == null ? null : ticket.getAssignee().getDisplayName(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt(),
                ticket.getDueAt(),
                ticket.getResolvedAt(),
                ticket.getResolutionNote(),
                ticket.getSlaCycle()
        );
    }
}

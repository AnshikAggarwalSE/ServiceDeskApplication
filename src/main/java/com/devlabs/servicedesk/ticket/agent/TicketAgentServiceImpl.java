package com.devlabs.servicedesk.ticket.agent;

import com.devlabs.servicedesk.history.EventType;
import com.devlabs.servicedesk.history.TicketEvent;
import com.devlabs.servicedesk.history.TicketEventRepository;
import com.devlabs.servicedesk.identity.Role;
import com.devlabs.servicedesk.identity.UserAccount;
import com.devlabs.servicedesk.identity.UserAccountRepository;
import com.devlabs.servicedesk.ticket.Ticket;
import com.devlabs.servicedesk.ticket.TicketRepository;
import com.devlabs.servicedesk.ticket.agent.dto.ResolutionNoteRequestDTO;
import com.devlabs.servicedesk.ticket.dto.TicketResponseDTO;
import com.devlabs.servicedesk.ticket.enums.TicketStatus;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class TicketAgentServiceImpl implements TicketAgentService {

    private final TicketRepository ticketRepository;
    private final TicketEventRepository ticketEventRepository;
    private final UserAccountRepository userAccountRepository;

    public TicketAgentServiceImpl(
            TicketRepository ticketRepository,
            TicketEventRepository ticketEventRepository,
            UserAccountRepository userAccountRepository
    ) {
        this.ticketRepository = ticketRepository;
        this.ticketEventRepository = ticketEventRepository;
        this.userAccountRepository = userAccountRepository;
    }


    @Override
    @Transactional(readOnly = true)
    public List<TicketResponseDTO> getUnassignedTickets(String username) {

        //Checks that this username belongs to AGENT
        validateUserAgent(username);

        //Fetch OPEN UNCLAIMED UNASSIGNED tickets with no assignee id--->agent
        List<Ticket> tickets = ticketRepository
                .findAllByStatusAndAssigneeIsNullOrderByCreatedAtDesc(TicketStatus.OPEN);

        //Convert each ticket entity to DTO returned by API
        List<TicketResponseDTO> ticketResponseDTOList = new ArrayList<>();

        for(Ticket ticket : tickets){
            TicketResponseDTO response = toResponse(ticket);
            ticketResponseDTOList.add(response);
        }

        return List.copyOf(ticketResponseDTOList);
        //or
            /*    return ticketRepository
                      .findAllByStatusAndAssigneeIsNullOrderByCreatedAtDsc(TicketStatus.OPEN)
                      .stream()
                      .map(this::toResponse)
                      .toList();
                    */
    }

    @Override
    @Transactional
    public TicketResponseDTO claimTicket(Long ticketId, String username) {

        UserAccount agent = validateUserAgent(username);
        Ticket ticket= findTicket(ticketId);

        //Ticket may already be claimed by someone else or NOT OPEN cant be claimed
        if(ticket.getStatus() != TicketStatus.OPEN || ticket.getAssignee() != null){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This ticket is no longer available to claim"
            );
        }
        Instant now = Instant.now();

        ticket.claim(agent, now);
        Ticket savedTicket = ticketRepository.save(ticket);

        ticketEventRepository.save(new TicketEvent(
                savedTicket,
                agent,
                EventType.CLAIMED,
                savedTicket.getSlaCycle(),
                "Ticket is claimed by "+ agent.getDisplayName(),
                now
        ));

        return toResponse(savedTicket);
    }


    @Override
    @Transactional
    public TicketResponseDTO resolveTicket(Long ticketId, String username, ResolutionNoteRequestDTO request) {
        UserAccount agent = validateUserAgent(username);
        Ticket ticket = findTicket(ticketId);

        if (ticket.getStatus() != TicketStatus.IN_PROGRESS) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only an in-progress ticket can be resolved"
            );
        }

        String note = request.note();
        Instant now = Instant.now();

        ticket.resolve(note, now);
        Ticket savedTicket = ticketRepository.save(ticket);

        ticketEventRepository.save(new TicketEvent(
                savedTicket,
                agent,
                EventType.RESOLVED,
                savedTicket.getSlaCycle(),
                note,
                now
        ));

        return toResponse(savedTicket);
    }

    //==========================================================================
    //--------Helper functions--------------------------------------------------

    private UserAccount validateUserAgent(String username) {
        UserAccount userAccount = userAccountRepository
                .findByUserName(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User Not Found"));

        if (userAccount.getRole() != Role.AGENT) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only Agent are allowed !");

        }
        return userAccount;
    }

    private Ticket findTicket(Long ticketId) {
        return ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ticket not found"
                ));
    }

    /*
      Converts the entity into the JSON response shape shared with employee APIs.
    */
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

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
import com.devlabs.servicedesk.ticket.agent.dto.TicketEventResponseDTO;
import com.devlabs.servicedesk.ticket.dto.TicketResponseDTO;
import com.devlabs.servicedesk.ticket.enums.TicketStatus;
import com.devlabs.servicedesk.ticket.mapper.TicketResponseMapper;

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
    private final TicketResponseMapper ticketResponseMapper;

    public TicketAgentServiceImpl(
            TicketRepository ticketRepository,
            TicketEventRepository ticketEventRepository,
            UserAccountRepository userAccountRepository,
            TicketResponseMapper ticketResponseMapper
    ) {
        this.ticketRepository = ticketRepository;
        this.ticketEventRepository = ticketEventRepository;
        this.userAccountRepository = userAccountRepository;
        this.ticketResponseMapper = ticketResponseMapper;
    }


    @Override
    @Transactional(readOnly = true)
    public List<TicketResponseDTO> getUnassignedTickets(String username) {

        //Checks that this username belongs to AGENT
        validateUserAgent(username);
        Instant now = Instant.now();

        //Fetch OPEN UNCLAIMED UNASSIGNED tickets with no assignee id--->agent
        List<Ticket> tickets = ticketRepository
                .findAllByStatusInAndAssigneeIsNullOrderByCreatedAtDesc(
                        List.of(TicketStatus.OPEN, TicketStatus.REOPENED)
                );

        //Convert each ticket entity to DTO returned by API
        List<TicketResponseDTO> ticketResponseDTOList = new ArrayList<>();

        for(Ticket ticket : tickets){
            if (isSlaBreachedOrOverdue(ticket, now)) {
                continue;
            }
            TicketResponseDTO response = ticketResponseMapper.toResponse(ticket);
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
    @Transactional(readOnly = true)
    public List<TicketResponseDTO> getMyTickets(String username) {
        validateUserAgent(username);

        return ticketRepository.findAllByAssignee_UserNameOrderByUpdatedAtDesc(username)
                .stream()
                .map(ticketResponseMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketResponseDTO> getMyClaimedTickets(String username) {
        validateUserAgent(username);
        Instant now = Instant.now();

        return ticketRepository.findAllByAssignee_UserNameOrderByUpdatedAtDesc(username)
                .stream()
                .filter(ticket -> ticket.getStatus() == TicketStatus.IN_PROGRESS
                        || ticket.getStatus() == TicketStatus.REOPENED)
                .filter(ticket -> !isSlaBreachedOrOverdue(ticket, now))
                .map(ticketResponseMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketResponseDTO> getMyResolvedTickets(String username) {
        validateUserAgent(username);

        return ticketRepository.findAllByAssignee_UserNameOrderByUpdatedAtDesc(username)
                .stream()
                .filter(ticket -> ticket.getStatus() == TicketStatus.RESOLVED)
                .map(ticketResponseMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketEventResponseDTO> getTicketHistory(Long ticketId, String username) {
        validateUserAgent(username);
        if (!ticketRepository.existsByIdAndAssignee_UserName(ticketId, username)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Ticket not found or is not assigned to this agent"
            );
        }
        return ticketEventRepository.findAllByTicket_IdOrderByOccurredAtAsc(ticketId)
                .stream()
                .map(event -> new TicketEventResponseDTO(
                        event.getEventType(),
                        event.getSlaCycle(),
                        event.getActor() == null ? "System" : event.getActor().getDisplayName(),
                        event.getMessage(),
                        event.getOccurredAt()
                ))
                .toList();
    }

    @Override
    @Transactional
    public TicketResponseDTO claimTicket(Long ticketId, String username) {

        UserAccount agent = validateUserAgent(username);
        Ticket ticket= findTicket(ticketId);
        Instant now = Instant.now();

        //Ticket may already be claimed by someone else or NOT OPEN cant be claimed
        if((ticket.getStatus() != TicketStatus.OPEN && ticket.getStatus() != TicketStatus.REOPENED)
                || ticket.getAssignee() != null){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This ticket is no longer available to claim"
            );
        }
        if (isSlaBreachedOrOverdue(ticket, now)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This ticket breached its SLA and must be reopened by its requester or a manager before an agent can claim it"
            );
        }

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

        return ticketResponseMapper.toResponse(savedTicket);
    }


    @Override
    @Transactional
    public TicketResponseDTO resolveTicket(Long ticketId, String username, ResolutionNoteRequestDTO request) {
        UserAccount agent = validateUserAgent(username);
        Ticket ticket = findTicket(ticketId);

        boolean assignedToAgent = ticket.getAssignee() != null
                && ticket.getAssignee().getId().equals(agent.getId());
        Instant now = Instant.now();
        if (!assignedToAgent
                || (ticket.getStatus() != TicketStatus.IN_PROGRESS
                && ticket.getStatus() != TicketStatus.REOPENED)
                || isSlaBreachedOrOverdue(ticket, now)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only your assigned ticket in an unbreached SLA cycle can be resolved"
            );
        }

        String note = request.note();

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

        return ticketResponseMapper.toResponse(savedTicket);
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

    private boolean isSlaBreachedOrOverdue(Ticket ticket, Instant now) {
        boolean active = ticket.getStatus() == TicketStatus.OPEN
                || ticket.getStatus() == TicketStatus.IN_PROGRESS
                || ticket.getStatus() == TicketStatus.REOPENED;
        return ticket.isSlaBreachedInCurrentCycle()
                || (active && !now.isBefore(ticket.getDueAt()));
    }

}

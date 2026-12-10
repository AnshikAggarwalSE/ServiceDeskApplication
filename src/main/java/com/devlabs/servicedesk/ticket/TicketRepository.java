package com.devlabs.servicedesk.ticket;

import com.devlabs.servicedesk.ticket.dto.TicketResponseDTO;
import com.devlabs.servicedesk.ticket.enums.Priority;
import com.devlabs.servicedesk.ticket.enums.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    Optional<Ticket> findByIdAndRequester_UserName(Long id, String username);

    boolean existsByRequester_UserNameAndTitleNormalizedAndPriority(
            String username,
            String titleNormalized,
            Priority priority
    );

    List<Ticket> findAllByRequester_UserNameOrderByCreatedAtDesc(String username);

    List<Ticket> findAllByStatusAndAssigneeIsNullOrderByCreatedAtDesc(TicketStatus ticketStatus);

    List<Ticket> findAllBySlaBreachedFalseAndDueAtBeforeAndStatusInOrderByDueAtAsc(
            Instant now,
            Collection<TicketStatus> activeStatuses
    );
}

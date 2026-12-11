package com.devlabs.servicedesk.ticket;

import com.devlabs.servicedesk.ticket.enums.Priority;
import com.devlabs.servicedesk.ticket.enums.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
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

    List<Ticket> findAllByStatusInAndAssigneeIsNullOrderByCreatedAtDesc(List<TicketStatus> statuses);

    List<Ticket> findAllByAssignee_UserNameOrderByUpdatedAtDesc(String username);

    boolean existsByIdAndAssignee_UserName(Long id, String username);

    @Query("""
            select ticket from Ticket ticket
            where ticket.dueAt < :now
              and ticket.status in :activeStatuses
              and (ticket.slaBreachCycle is null or ticket.slaBreachCycle <> ticket.slaCycle)
            order by ticket.dueAt asc
            """)
    List<Ticket> findOverdueTicketsNotBreachedInCurrentCycle(
            @Param("now") Instant now,
            @Param("activeStatuses") List<TicketStatus> activeStatuses
    );
}

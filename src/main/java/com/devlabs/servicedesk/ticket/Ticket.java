package com.devlabs.servicedesk.ticket;

import com.devlabs.servicedesk.identity.UserAccount;
import com.devlabs.servicedesk.ticket.enums.Priority;
import com.devlabs.servicedesk.ticket.enums.TicketStatus;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.Instant;
import java.time.Duration;
import java.util.Locale;

@Getter
@Entity
@Table(name = "tickets")
public class Ticket {

    //Since your @Id is on a field, JPA uses field access and can load fields without setters.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;    //101

    @Column(nullable = false, length = 120)
    private String title;   //"Laptop is hanging"

    @Column(name = "title_normalized", nullable = false, length = 120)
    private String titleNormalized;

    @Column(nullable = false, length = 2000)
    private String description; //"During multitasking and more than 6 tabs concurrently running, Laptop OS hangs for more than 2 minutes"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Priority priority;//HIGH--->ENUM

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketStatus status; //OPEN

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requester_id",nullable = false)
    private UserAccount requester;  //Maya (user_accounts.id = 11)   //It is foreign key and not nullable

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")
    private UserAccount assignee;    //null    //It is foreign key and can be null nullable

    @Column(name ="created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name ="due_at", nullable = false)
    private Instant dueAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt; //It can be nullable

    @Column(name = "resolution_note", length = 500)
    private String resolutionNote; //It can also be nullable
    //@Min(1)

    @Column(name = "sla_cycle", nullable = false)
    private int slaCycle;   //1     //it will always start with 1

    @Column(name = "sla_breached", nullable = false)
    private boolean slaBreached;

    @Column(name = "sla_breach_cycle")
    private Integer slaBreachCycle;

    @Version
    @Column(nullable = false)
    private long version;
   // The no-argument constructor is needed so Hibernate/JPA can create an entity when it reads a database row. It uses reflection to instantiate the class, then fills in its fields.
    protected Ticket(){} //Public would work too; protected is commonly used to discourage application code from creating an empty, incomplete entity.

    //The parameterized constructor is for your application code to create a valid entity.
    public Ticket(String title, String description, Priority priority, UserAccount requester,Instant createdAt,Instant dueAt) {
        this.title = title.trim();
        this.titleNormalized = title.trim().toLowerCase(Locale.ROOT);
        this.description = description;
        this.priority = priority;
        this.status = TicketStatus.OPEN;
        this.requester = requester;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
        this.dueAt = dueAt;
        this.slaCycle = 1;
    }

    //==========================================================
    //Agent Ticket LIFECYCLE
    //==========================================================
    public void claim(UserAccount agent, Instant now){
        this.assignee = agent;
        this.status = TicketStatus.IN_PROGRESS;
        this.updatedAt = now;
    }

    public void resolve(String note, Instant now){
        this.status = TicketStatus.RESOLVED;
        this.resolvedAt = now;
        this.resolutionNote = note;
        this.updatedAt = now;
    }

    //===============================================================
    //Manager Ticket Lifecycle
    //===============================================================
    public void markSlaBreached(Instant now) {
        this.slaBreached = true;
        this.slaBreachCycle = this.slaCycle;
        this.updatedAt = now;
    }

    public void reopen(Instant now, Duration slaDuration) {
        this.slaCycle++;
        this.status = TicketStatus.REOPENED;
        this.assignee = null;
        this.dueAt = now.plus(slaDuration);
        this.resolvedAt = null;
        this.resolutionNote = null;
        this.updatedAt = now;
    }

    public boolean isSlaBreachedInCurrentCycle() {
        return slaBreachCycle != null && slaBreachCycle == slaCycle;
    }

   /* public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Priority getPriority() {
        return priority;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public UserAccount getRequester() {
        return requester;
    }

    public UserAccount getAssignee() {
        return assignee;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getDueAt() {
        return dueAt;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public String getResolutionNote() {
        return resolutionNote;
    }

    public int getSlaCycle() {
        return slaCycle;
    }
    */
}

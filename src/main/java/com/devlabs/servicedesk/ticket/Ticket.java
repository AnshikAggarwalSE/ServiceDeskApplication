package com.devlabs.servicedesk.ticket;

import com.devlabs.servicedesk.ticket.enums.Priority;
import com.devlabs.servicedesk.ticket.enums.TicketStatus;
import jakarta.persistence.*;

import java.security.Timestamp;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;    //101

    @Column(name= "title")
    private String title;   //"Laptop is hanging"

    @Column(name = "description")
    private String description; //"During multitasking and more than 6 tabs concurrently running, Laptop OS hangs for more than 2 minutes"
    private Priority priority;  //HIGH--->ENUM
    private TicketStatus status;  //OPEN
    private Long requesterId;  //Maya (user_accounts.id = 11)   //It is foreign key
    private Long assigneeId;    //null    //It is foreign key and can be null nullable
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private Timestamp dueAt;
    private Timestamp resolvedAt; //It can be nullable
    private String resolutionNote; //It can also be nullable
    //@Min(1)
    private int slaCycle;   //1     //it will always start with 1
}

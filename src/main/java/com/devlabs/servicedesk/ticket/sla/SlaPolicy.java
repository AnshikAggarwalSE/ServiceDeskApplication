package com.devlabs.servicedesk.ticket.sla;

import com.devlabs.servicedesk.ticket.enums.Priority;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class SlaPolicy {

    public Duration durationFor(Priority priority) {
        return switch (priority) {
            case HIGH -> Duration.ofHours(2);
            case MEDIUM -> Duration.ofHours(8);
            case LOW -> Duration.ofHours(24);
        };
    }
}

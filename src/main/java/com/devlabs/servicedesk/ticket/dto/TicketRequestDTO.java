package com.devlabs.servicedesk.ticket.dto;

import com.devlabs.servicedesk.ticket.enums.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Locale;

public record TicketRequestDTO(
        @NotBlank
        @Size(min = 5, max = 120)
        String title,

        @NotBlank
        @Size(min = 10, max = 2000)
        String description,

        @NotNull
        Priority priority
) {
        public TicketRequestDTO{
                if(title != null)
                        title = title
                                .trim()
                                .replaceAll("\\s+", " ");
        }

}

// Now "  abc " becomes "abc" and fails the minimum length; "  Laptop issue  " becomes "Laptop issue" and passes.

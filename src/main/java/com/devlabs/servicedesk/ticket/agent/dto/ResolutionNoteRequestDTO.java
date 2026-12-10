package com.devlabs.servicedesk.ticket.agent.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResolutionNoteRequestDTO(
        @NotBlank
        @Size(max = 500)
        String note
) {}

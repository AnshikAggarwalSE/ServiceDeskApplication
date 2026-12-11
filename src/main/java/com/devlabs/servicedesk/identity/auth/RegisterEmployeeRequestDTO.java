package com.devlabs.servicedesk.identity.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterEmployeeRequestDTO(
        @NotBlank
        @Size(max = 100)
        String username,

        @NotBlank
        @Size(max = 150)
        String displayName,

        @NotBlank
        @Size(min = 8, max = 72)
        String password
) {
}

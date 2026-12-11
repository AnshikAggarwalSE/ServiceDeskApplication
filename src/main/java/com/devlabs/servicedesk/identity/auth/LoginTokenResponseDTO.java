package com.devlabs.servicedesk.identity.auth;

import java.time.Instant;

public record LoginTokenResponseDTO(
        String accessToken,
        String tokenType,
        Instant expiresAt
) {
}

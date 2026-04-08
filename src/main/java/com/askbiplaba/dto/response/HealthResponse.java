package com.askbiplaba.dto.response;

import java.time.LocalDateTime;

public record HealthResponse(
        String status,
        LocalDateTime timestamp,
        String service
) {}

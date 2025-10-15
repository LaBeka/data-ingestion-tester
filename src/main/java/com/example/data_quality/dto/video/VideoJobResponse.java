package com.example.data_quality.dto.video;

import java.time.Instant;
import java.util.UUID;

public record VideoJobResponse(
        UUID id,
        String status,
        String fileName,
        String bucket,
        String objectKey,
        String errorMessage,
        Instant createdAt,
        Instant updatedAt
        ) {
}

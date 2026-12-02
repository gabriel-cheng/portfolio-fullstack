package com.example.ghcarvalho.portfolio.project.application.dto.generalcontent;

import java.time.OffsetDateTime;
import java.util.UUID;

public record GeneralContentResponseDto(
        UUID id,
        String resumeUrl,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}

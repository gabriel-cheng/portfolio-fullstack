package com.example.ghcarvalho.portfolio.project.domain.generalcontent;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

public class GeneralContent {

    private static final int MAX_RESUME_URL_LENGTH = 500;

    private final UUID id;
    private String resumeUrl;
    private final OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    private GeneralContent(
            UUID id,
            String resumeUrl,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt
    ) {
        this.id = Objects.requireNonNull(id, "O id é obrigatório.");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt é obrigatório.");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt é obrigatório.");
        this.resumeUrl = normalizeAndValidateResumeUrl(resumeUrl);
    }

    public static GeneralContent create(String resumeUrl) {
        OffsetDateTime now = OffsetDateTime.now();
        return new GeneralContent(
                UUID.randomUUID(),
                resumeUrl,
                now,
                now
        );
    }

    public static GeneralContent restore(
            UUID id,
            String resumeUrl,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt
    ) {
        return new GeneralContent(
                id,
                resumeUrl,
                createdAt,
                updatedAt
        );
    }

    public void update(String resumeUrl) {
        this.resumeUrl = normalizeAndValidateResumeUrl(resumeUrl);
        this.updatedAt = OffsetDateTime.now();
    }

    private static String normalizeAndValidateResumeUrl(String resumeUrl) {
        if (resumeUrl == null || resumeUrl.isBlank()) {
            return null;
        }
        String trimmed = resumeUrl.trim();
        if (trimmed.length() > MAX_RESUME_URL_LENGTH) {
            throw new IllegalArgumentException(
                    "O link do currículo não pode ultrapassar 500 caracteres."
            );
        }
        return trimmed;
    }

    public UUID getId() {
        return id;
    }

    public String getResumeUrl() {
        return resumeUrl;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}

package com.example.ghcarvalho.portfolio.project.application.dto.generalcontent;

import jakarta.validation.constraints.Size;

public record GeneralContentRequestDto(
        @Size(max = 500, message = "O link do currículo deve ter no máximo 500 caracteres.")
        String resumeUrl
) {
}

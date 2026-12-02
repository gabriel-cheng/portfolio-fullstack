package com.example.ghcarvalho.portfolio.project.application.service.generalcontent;

import com.example.ghcarvalho.portfolio.project.application.dto.generalcontent.GeneralContentRequestDto;
import com.example.ghcarvalho.portfolio.project.application.dto.generalcontent.GeneralContentResponseDto;
import com.example.ghcarvalho.portfolio.project.application.dto.generalcontent.PublicGeneralContentResponseDto;
import com.example.ghcarvalho.portfolio.project.domain.generalcontent.GeneralContent;
import com.example.ghcarvalho.portfolio.project.domain.generalcontent.GeneralContentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GeneralContentService {

    private final GeneralContentRepository generalContentRepository;

    public GeneralContentService(GeneralContentRepository generalContentRepository) {
        this.generalContentRepository = generalContentRepository;
    }

    @Transactional(readOnly = true)
    public GeneralContentResponseDto getAdminContent() {
        return generalContentRepository.findCurrent()
                .map(this::toResponse)
                .orElseGet(() -> new GeneralContentResponseDto(null, null, null, null));
    }

    @Transactional(readOnly = true)
    public PublicGeneralContentResponseDto getPublicContent() {
        return generalContentRepository.findCurrent()
                .map(content -> new PublicGeneralContentResponseDto(content.getResumeUrl()))
                .orElseGet(() -> new PublicGeneralContentResponseDto(null));
    }

    @Transactional
    public GeneralContentResponseDto update(GeneralContentRequestDto request) {
        GeneralContent content = generalContentRepository.findCurrent()
                .map(existing -> {
                    existing.update(request.resumeUrl());
                    return existing;
                })
                .orElseGet(() -> GeneralContent.create(request.resumeUrl()));

        return toResponse(generalContentRepository.save(content));
    }

    private GeneralContentResponseDto toResponse(GeneralContent domain) {
        return new GeneralContentResponseDto(
                domain.getId(),
                domain.getResumeUrl(),
                domain.getCreatedAt(),
                domain.getUpdatedAt()
        );
    }
}

package com.example.ghcarvalho.portfolio.project.infra.controller.generalcontent;

import com.example.ghcarvalho.portfolio.project.application.dto.generalcontent.PublicGeneralContentResponseDto;
import com.example.ghcarvalho.portfolio.project.application.service.generalcontent.GeneralContentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/public/general-contents")
public class PublicGeneralContentController {

    private final GeneralContentService generalContentService;

    public PublicGeneralContentController(GeneralContentService generalContentService) {
        this.generalContentService = generalContentService;
    }

    @GetMapping
    public PublicGeneralContentResponseDto get() {
        return generalContentService.getPublicContent();
    }
}

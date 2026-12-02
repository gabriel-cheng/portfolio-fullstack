package com.example.ghcarvalho.portfolio.project.infra.controller.generalcontent;

import com.example.ghcarvalho.portfolio.project.application.dto.generalcontent.GeneralContentRequestDto;
import com.example.ghcarvalho.portfolio.project.application.dto.generalcontent.GeneralContentResponseDto;
import com.example.ghcarvalho.portfolio.project.application.service.generalcontent.GeneralContentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/general-contents")
public class AdminGeneralContentController {

    private final GeneralContentService generalContentService;

    public AdminGeneralContentController(GeneralContentService generalContentService) {
        this.generalContentService = generalContentService;
    }

    @GetMapping
    public GeneralContentResponseDto get() {
        return generalContentService.getAdminContent();
    }

    @PutMapping
    public GeneralContentResponseDto update(
            @Valid @RequestBody GeneralContentRequestDto request
    ) {
        return generalContentService.update(request);
    }
}

package com.example.ghcarvalho.portfolio.project.domain.generalcontent;

import java.util.Optional;

public interface GeneralContentRepository {

    Optional<GeneralContent> findCurrent();

    GeneralContent save(GeneralContent generalContent);
}

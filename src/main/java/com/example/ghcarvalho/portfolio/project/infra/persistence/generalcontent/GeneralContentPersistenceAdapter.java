package com.example.ghcarvalho.portfolio.project.infra.persistence.generalcontent;

import com.example.ghcarvalho.portfolio.project.domain.generalcontent.GeneralContent;
import com.example.ghcarvalho.portfolio.project.domain.generalcontent.GeneralContentRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Optional;

@Repository
public class GeneralContentPersistenceAdapter implements GeneralContentRepository {

    private final GeneralContentJpaRepository jpaRepository;

    public GeneralContentPersistenceAdapter(GeneralContentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<GeneralContent> findCurrent() {
        return jpaRepository.findFirstByOrderByCreatedAtAsc().map(this::toDomain);
    }

    @Override
    @Transactional
    public GeneralContent save(GeneralContent generalContent) {
        OffsetDateTime now = OffsetDateTime.now();

        GeneralContentEntity entity = jpaRepository
                .findById(generalContent.getId())
                .orElseGet(GeneralContentEntity::new);

        if (entity.getId() == null) {
            entity.setId(generalContent.getId());
            entity.setCreatedAt(
                    generalContent.getCreatedAt() != null
                            ? generalContent.getCreatedAt()
                            : now
            );
        }

        entity.setResumeUrl(generalContent.getResumeUrl());
        entity.setUpdatedAt(now);

        return toDomain(jpaRepository.save(entity));
    }

    private GeneralContent toDomain(GeneralContentEntity entity) {
        return GeneralContent.restore(
                entity.getId(),
                entity.getResumeUrl(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}

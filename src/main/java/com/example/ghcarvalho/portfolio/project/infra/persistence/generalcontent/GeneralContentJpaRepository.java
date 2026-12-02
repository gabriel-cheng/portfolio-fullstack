package com.example.ghcarvalho.portfolio.project.infra.persistence.generalcontent;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface GeneralContentJpaRepository extends JpaRepository<GeneralContentEntity, UUID> {

    Optional<GeneralContentEntity> findFirstByOrderByCreatedAtAsc();
}

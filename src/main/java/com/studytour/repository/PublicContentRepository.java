package com.studytour.repository;

import com.studytour.entity.PublicContent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PublicContentRepository extends JpaRepository<PublicContent, Long> {
    Optional<PublicContent> findByType(String type);
}

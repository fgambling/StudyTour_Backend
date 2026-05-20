package com.studytour.repository;

import com.studytour.entity.Video;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VideoRepository extends JpaRepository<Video, Long> {
    Page<Video> findByEnabledTrueOrderByCreatedAtDesc(Pageable pageable);
}

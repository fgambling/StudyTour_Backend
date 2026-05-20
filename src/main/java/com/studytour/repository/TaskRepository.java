package com.studytour.repository;

import com.studytour.entity.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
    Page<Task> findByRequiredLevelLessThanEqualOrderByCreatedAtDesc(Integer level, Pageable pageable);
    Page<Task> findByStatusOrderByPublishTimeDesc(Integer status, Pageable pageable);
    Page<Task> findAllByOrderByPublishTimeDesc(Pageable pageable);
    long count();
}

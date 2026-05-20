package com.studytour.repository;

import com.studytour.entity.Activity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivityRepository extends JpaRepository<Activity, Long> {
    Page<Activity> findAllByOrderByCreatedAtDesc(Pageable pageable);
    Page<Activity> findAllByOrderByStartTimeAsc(Pageable pageable);
    Page<Activity> findByStatusInOrderByStartTimeAsc(List<Integer> statuses, Pageable pageable);
    Page<Activity> findByStatusOrderByCreatedAtDesc(Integer status, Pageable pageable);
    List<Activity> findByStatusInAndImageUrlIsNotNullOrderByStartTimeAsc(List<Integer> statuses, Pageable pageable);
    long count();
}

package com.studytour.repository;

import com.studytour.entity.Activity;
import com.studytour.entity.ActivityParticipant;
import com.studytour.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivityParticipantRepository extends JpaRepository<ActivityParticipant, Long> {
    boolean existsByActivityAndUser(Activity activity, User user);
    List<ActivityParticipant> findByUser(User user);
    List<ActivityParticipant> findByActivityOrderByJoinedAtAsc(Activity activity);
    Page<ActivityParticipant> findByUser(User user, Pageable pageable);
}

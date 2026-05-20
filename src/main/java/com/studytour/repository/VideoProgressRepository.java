package com.studytour.repository;

import com.studytour.entity.Video;
import com.studytour.entity.VideoProgress;
import com.studytour.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VideoProgressRepository extends JpaRepository<VideoProgress, Long> {
    Optional<VideoProgress> findByVideoAndUser(Video video, User user);
}

package com.studytour.repository;

import com.studytour.entity.Score;
import com.studytour.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ScoreRepository extends JpaRepository<Score, Long> {
    List<Score> findByUserAndType(User user, String type);
    List<Score> findByUser(User user);
    List<Score> findByTypeOrderByCreatedAtDesc(String type);

    @Query("SELECT AVG(s.score) FROM Score s WHERE s.user = :user AND s.type = :type")
    Double avgScoreByUserAndType(User user, String type);
}

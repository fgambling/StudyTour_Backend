package com.studytour.repository;

import com.studytour.entity.Exam;
import com.studytour.entity.ExamRecord;
import com.studytour.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExamRecordRepository extends JpaRepository<ExamRecord, Long> {
    List<ExamRecord> findByUserOrderByCreatedAtDesc(User user);
    List<ExamRecord> findByExamAndUser(Exam exam, User user);
}

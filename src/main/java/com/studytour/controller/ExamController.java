package com.studytour.controller;

import com.studytour.dto.Result;
import com.studytour.entity.*;
import com.studytour.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/exams")
@RequiredArgsConstructor
public class ExamController {

    private final ExamRepository examRepository;
    private final ExamRecordRepository examRecordRepository;
    private final UserRepository userRepository;

    @GetMapping
    public Result<Page<Exam>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(examRepository.findByEnabledTrueOrderByCreatedAtDesc(PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    public Result<Exam> detail(@PathVariable Long id) {
        return examRepository.findById(id)
                .map(Result::success)
                .orElse(Result.error(404, "考试不存在"));
    }

    @PostMapping("/{id}/submit")
    public Result<Map<String, Object>> submit(@PathVariable Long id,
                                               @RequestBody Map<String, String> answers,
                                               Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        User user = userRepository.findById(userId).orElseThrow();
        Exam exam = examRepository.findById(id).orElse(null);
        if (exam == null) return Result.error(404, "考试不存在");

        int totalScore = 0;
        for (Question q : exam.getQuestions()) {
            String answer = answers.get(String.valueOf(q.getId()));
            if (q.getCorrectAnswer().equals(answer)) {
                totalScore += q.getScore();
            }
        }

        boolean passed = totalScore >= exam.getPassScore();
        ExamRecord record = new ExamRecord();
        record.setExam(exam);
        record.setUser(user);
        record.setScore(totalScore);
        record.setPassed(passed);
        examRecordRepository.save(record);

        return Result.success(Map.of("score", totalScore, "passed", passed, "passScore", exam.getPassScore()));
    }

    @GetMapping("/records")
    public Result<?> myRecords(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        User user = userRepository.findById(userId).orElseThrow();
        return Result.success(examRecordRepository.findByUserOrderByCreatedAtDesc(user));
    }
}

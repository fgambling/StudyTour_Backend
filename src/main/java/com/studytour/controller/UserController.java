package com.studytour.controller;

import com.studytour.dto.Result;
import com.studytour.entity.ActivityParticipant;
import com.studytour.entity.Score;
import com.studytour.entity.User;
import com.studytour.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final ScoreRepository scoreRepository;
    private final ActivityParticipantRepository participantRepository;
    private final WithdrawalRepository withdrawalRepository;

    @GetMapping("/me")
    public Result<User> me(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return userRepository.findById(userId)
                .map(Result::success)
                .orElse(Result.error(404, "用户不存在"));
    }

    @PutMapping("/me")
    public Result<String> updateMe(@RequestBody Map<String, String> body, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        User user = userRepository.findById(userId).orElseThrow();
        if (body.containsKey("nickname")) user.setNickname(body.get("nickname"));
        if (body.containsKey("avatar")) user.setAvatar(body.get("avatar"));
        userRepository.save(user);
        return Result.success("更新成功");
    }

    @GetMapping("/scores")
    public Result<Map<String, Object>> scores(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        User user = userRepository.findById(userId).orElseThrow();
        java.util.HashMap<String, Object> result = new java.util.HashMap<>();
        result.put("video",    scoreRepository.avgScoreByUserAndType(user, "video"));
        result.put("exam",     scoreRepository.avgScoreByUserAndType(user, "exam"));
        result.put("activity", scoreRepository.avgScoreByUserAndType(user, "activity"));
        result.put("mentor",   scoreRepository.avgScoreByUserAndType(user, "mentor"));
        result.put("details",  scoreRepository.findByUser(user));
        return Result.success(result);
    }

    @GetMapping("/activities")
    public Result<List<ActivityParticipant>> myActivities(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        User user = userRepository.findById(userId).orElseThrow();
        return Result.success(participantRepository.findByUser(user));
    }

    @DeleteMapping("/me")
    public Result<String> deleteAccount(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        userRepository.deleteById(userId);
        return Result.success("账号已注销");
    }
}

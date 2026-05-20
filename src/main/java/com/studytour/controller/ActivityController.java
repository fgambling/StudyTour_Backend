package com.studytour.controller;

import com.studytour.dto.Result;
import com.studytour.entity.Activity;
import com.studytour.entity.ActivityParticipant;
import com.studytour.entity.User;
import com.studytour.repository.ActivityParticipantRepository;
import com.studytour.repository.ActivityRepository;
import com.studytour.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityRepository activityRepository;
    private final ActivityParticipantRepository participantRepository;
    private final UserRepository userRepository;

    @GetMapping("/banners")
    public Result<List<Activity>> banners() {
        List<Activity> list = activityRepository.findByStatusInAndImageUrlIsNotNullOrderByStartTimeAsc(
                List.of(0, 1), PageRequest.of(0, 5));
        return Result.success(list);
    }

    @GetMapping
    public Result<Page<Activity>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        // 不展示已结束的活动
        return Result.success(activityRepository.findByStatusInOrderByStartTimeAsc(
                List.of(0, 1), PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    public Result<Activity> detail(@PathVariable Long id) {
        return activityRepository.findById(id)
                .map(Result::success)
                .orElse(Result.error(404, "活动不存在"));
    }

    @PostMapping("/{id}/join")
    public Result<String> join(@PathVariable Long id, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        User user = userRepository.findById(userId).orElseThrow();
        Activity activity = activityRepository.findById(id).orElse(null);
        if (activity == null) return Result.error(404, "活动不存在");
        if (activity.getStatus() == 2) return Result.error(400, "活动已结束");
        if (participantRepository.existsByActivityAndUser(activity, user)) {
            return Result.error(400, "已参与该活动");
        }
        ActivityParticipant p = new ActivityParticipant();
        p.setActivity(activity);
        p.setUser(user);
        participantRepository.save(p);
        activity.setParticipantCount(activity.getParticipantCount() + 1);
        activityRepository.save(activity);
        return Result.success("报名成功");
    }
}

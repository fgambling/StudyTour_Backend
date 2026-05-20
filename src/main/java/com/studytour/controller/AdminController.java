package com.studytour.controller;

import com.studytour.dto.Result;
import com.studytour.entity.*;
import com.studytour.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final ActivityRepository activityRepository;
    private final ActivityParticipantRepository activityParticipantRepository;
    private final TaskRepository taskRepository;
    private final TaskOrderRepository taskOrderRepository;
    private final WithdrawalRepository withdrawalRepository;
    private final ScoreRepository scoreRepository;
    private final SubAccountRepository subAccountRepository;
    private final PublicContentRepository publicContentRepository;
    private final PasswordEncoder passwordEncoder;

    // ======== 用户管理 ========

    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_user_manage')")
    @GetMapping("/users")
    public Result<Page<User>> users(@RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "20") int size,
                                     @RequestParam(required = false) Integer status,
                                     @RequestParam(required = false) String keyword) {
        PageRequest pr = PageRequest.of(page, size);
        if (status != null && keyword != null && !keyword.isBlank()) {
            return Result.success(userRepository.searchByStatusAndKeyword(status, keyword, pr));
        }
        if (status != null) {
            return Result.success(userRepository.findByStatus(status, pr));
        }
        return Result.success(userRepository.findAll(pr));
    }

    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_user_manage')")
    @PutMapping("/users/{id}")
    public Result<String> updateUser(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) return Result.error(404, "用户不存在");
        if (body.containsKey("nickname"))   user.setNickname((String) body.get("nickname"));
        if (body.containsKey("realName"))   user.setRealName((String) body.get("realName"));
        if (body.containsKey("department")) user.setDepartment((String) body.get("department"));
        if (body.containsKey("workNumber")) user.setWorkNumber((String) body.get("workNumber"));
        if (body.containsKey("phone"))      user.setPhone((String) body.get("phone"));
        if (body.containsKey("email"))      user.setEmail((String) body.get("email"));
        if (body.containsKey("level"))      user.setLevel(((Number) body.get("level")).intValue());
        if (body.containsKey("balance"))    user.setBalance(new java.math.BigDecimal(body.get("balance").toString()));
        userRepository.save(user);
        return Result.success("保存成功");
    }

    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_user_manage')")
    @PutMapping("/users/{id}/status")
    public Result<String> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) return Result.error(404, "用户不存在");
        user.setStatus(body.get("status"));
        userRepository.save(user);
        return Result.success("状态已更新");
    }

    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_user_manage')")
    @PutMapping("/users/{id}/level")
    public Result<String> updateUserLevel(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) return Result.error(404, "用户不存在");
        user.setLevel(body.get("level"));
        userRepository.save(user);
        return Result.success("等级已更新");
    }

    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_user_manage')")
    @DeleteMapping("/users/{id}")
    public Result<String> deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
        return Result.success("用户已删除");
    }

    // ======== 活动管理 ========

    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_activity_manage')")
    @GetMapping("/activities")
    public Result<Page<Activity>> activities(@RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "20") int size,
                                              @RequestParam(required = false) Integer status) {
        PageRequest pr = PageRequest.of(page, size);
        if (status != null) {
            return Result.success(activityRepository.findByStatusOrderByCreatedAtDesc(status, pr));
        }
        return Result.success(activityRepository.findAllByOrderByCreatedAtDesc(pr));
    }

    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_activity_manage')")
    @PostMapping("/activities")
    public Result<Activity> createActivity(@RequestBody Activity activity, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        userRepository.findById(userId).ifPresent(activity::setCreator);
        activity.setParticipantCount(0);
        return Result.success(activityRepository.save(activity));
    }

    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_activity_manage')")
    @PutMapping("/activities/{id}")
    public Result<Activity> updateActivity(@PathVariable Long id, @RequestBody Activity req) {
        Activity activity = activityRepository.findById(id).orElse(null);
        if (activity == null) return Result.error(404, "活动不存在");
        activity.setTitle(req.getTitle());
        activity.setContent(req.getContent());
        activity.setStartTime(req.getStartTime());
        activity.setEndTime(req.getEndTime());
        activity.setRequirement(req.getRequirement());
        if (req.getImageUrl() != null) activity.setImageUrl(req.getImageUrl());

        // 根据时间立即重新计算状态
        LocalDateTime now = LocalDateTime.now();
        if (activity.getEndTime() != null && now.isAfter(activity.getEndTime())) {
            activity.setStatus(2);
        } else if (activity.getStartTime() != null && !now.isBefore(activity.getStartTime())) {
            activity.setStatus(1);
        } else {
            activity.setStatus(0);
        }
        return Result.success(activityRepository.save(activity));
    }

    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_activity_manage')")
    @PutMapping("/activities/{id}/status")
    public Result<String> updateActivityStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Activity activity = activityRepository.findById(id).orElse(null);
        if (activity == null) return Result.error(404, "活动不存在");
        activity.setStatus(body.get("status"));
        activityRepository.save(activity);
        return Result.success("状态已更新");
    }

    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_activity_manage')")
    @GetMapping("/activities/{id}/participants")
    public Result<?> activityParticipants(@PathVariable Long id) {
        Activity activity = activityRepository.findById(id).orElse(null);
        if (activity == null) return Result.error(404, "活动不存在");
        return Result.success(activityParticipantRepository.findByActivityOrderByJoinedAtAsc(activity));
    }

    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_activity_manage')")
    @PutMapping("/activities/participants/{participantId}/attendance")
    public Result<String> updateAttendance(@PathVariable Long participantId,
                                            @RequestBody Map<String, Integer> body) {
        ActivityParticipant p = activityParticipantRepository.findById(participantId).orElse(null);
        if (p == null) return Result.error(404, "参与记录不存在");
        Integer status = body.get("attendanceStatus");
        p.setAttendanceStatus(status);
        if (status != null && status == 1) p.setCheckedInAt(java.time.LocalDateTime.now());
        activityParticipantRepository.save(p);
        return Result.success("已更新");
    }

    // ======== 任务管理 ========

    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_task_manage')")
    @GetMapping("/tasks")
    public Result<Page<Task>> tasks(@RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "20") int size,
                                     @RequestParam(required = false) Integer status) {
        PageRequest pr = PageRequest.of(page, size);
        if (status != null) {
            return Result.success(taskRepository.findByStatusOrderByPublishTimeDesc(status, pr));
        }
        return Result.success(taskRepository.findAllByOrderByPublishTimeDesc(pr));
    }

    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_task_manage')")
    @PostMapping("/tasks")
    public Result<Task> createTask(@RequestBody Task task, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        userRepository.findById(userId).ifPresent(task::setCreator);
        return Result.success(taskRepository.save(task));
    }

    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_task_manage')")
    @PutMapping("/tasks/{id}")
    public Result<Task> updateTask(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Task task = taskRepository.findById(id).orElse(null);
        if (task == null) return Result.error(404, "任务不存在");
        if (body.containsKey("title"))          task.setTitle((String) body.get("title"));
        if (body.containsKey("description"))    task.setDescription((String) body.get("description"));
        if (body.containsKey("commission"))     task.setCommission(new java.math.BigDecimal(body.get("commission").toString()));
        if (body.containsKey("requiredCount"))  task.setRequiredCount(((Number) body.get("requiredCount")).intValue());
        if (body.containsKey("requiredLevel"))  task.setRequiredLevel(((Number) body.get("requiredLevel")).intValue());
        if (body.containsKey("status"))         task.setStatus(((Number) body.get("status")).intValue());
        if (body.containsKey("publishTime") && body.get("publishTime") != null)
            task.setPublishTime(java.time.Instant.parse(body.get("publishTime").toString()).atZone(java.time.ZoneId.systemDefault()).toLocalDateTime());
        return Result.success(taskRepository.save(task));
    }

    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_task_manage')")
    @GetMapping("/task-orders")
    public Result<?> taskOrders(@RequestParam(required = false) Integer status,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "20") int size) {
        if (status != null) {
            return Result.success(taskOrderRepository.findByStatus(status));
        }
        return Result.success(taskOrderRepository.findAll(PageRequest.of(page, size)));
    }

    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_task_manage')")
    @PutMapping("/task-orders/{id}/review")
    public Result<String> reviewTaskOrder(@PathVariable Long id,
                                           @RequestBody Map<String, Object> body,
                                           Authentication auth) {
        TaskOrder order = taskOrderRepository.findById(id).orElse(null);
        if (order == null) return Result.error(404, "订单不存在");
        Integer status = (Integer) body.get("status");
        order.setStatus(status);
        order.setReviewNote((String) body.get("note"));
        order.setReviewedAt(LocalDateTime.now());
        Long adminId = (Long) auth.getPrincipal();
        userRepository.findById(adminId).ifPresent(order::setReviewer);

        if (status == 2) {
            User user = order.getUser();
            if (user != null && order.getTask() != null && order.getTask().getCommission() != null) {
                user.setBalance(user.getBalance().add(order.getTask().getCommission()));
                userRepository.save(user);
            }
        }
        taskOrderRepository.save(order);
        return Result.success("审核完成");
    }

    // ======== 评分管理 ========

    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_score_manage')")
    @GetMapping("/scores")
    public Result<?> getScores(@RequestParam(required = false) String type) {
        if (type != null) return Result.success(scoreRepository.findByTypeOrderByCreatedAtDesc(type));
        return Result.success(scoreRepository.findAll());
    }

    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_score_manage')")
    @PostMapping("/scores")
    public Result<String> addScore(@RequestBody Map<String, Object> body, Authentication auth) {
        Long targetUserId = Long.parseLong(body.get("userId").toString());
        User targetUser = userRepository.findById(targetUserId).orElse(null);
        if (targetUser == null) return Result.error(404, "用户不存在");

        Long adminId = (Long) auth.getPrincipal();
        Score score = new Score();
        score.setUser(targetUser);
        score.setType((String) body.get("type"));
        score.setRelatedId(body.get("relatedId") != null ? Long.parseLong(body.get("relatedId").toString()) : null);
        score.setScore(Integer.parseInt(body.get("score").toString()));
        score.setComment((String) body.get("comment"));
        userRepository.findById(adminId).ifPresent(score::setGrader);
        scoreRepository.save(score);
        return Result.success("评分成功");
    }

    // ======== 提现管理 ========

    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_withdrawal_manage')")
    @GetMapping("/withdrawals")
    public Result<Page<Withdrawal>> withdrawals(@RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "20") int size,
                                                  @RequestParam(required = false) Integer status) {
        PageRequest pr = PageRequest.of(page, size);
        if (status != null) return Result.success(withdrawalRepository.findByStatusOrderByCreatedAtDesc(status, pr));
        return Result.success(withdrawalRepository.findAllByOrderByCreatedAtDesc(pr));
    }

    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_withdrawal_manage')")
    @PutMapping("/withdrawals/{id}/review")
    public Result<String> reviewWithdrawal(@PathVariable Long id,
                                            @RequestBody Map<String, Object> body,
                                            Authentication auth) {
        Withdrawal w = withdrawalRepository.findById(id).orElse(null);
        if (w == null) return Result.error(404, "申请不存在");
        if (w.getStatus() != 0) return Result.error(400, "已处理");

        Integer status = (Integer) body.get("status");
        w.setStatus(status);
        w.setReviewedAt(LocalDateTime.now());
        Long adminId = (Long) auth.getPrincipal();
        userRepository.findById(adminId).ifPresent(w::setReviewer);

        if (status == 2) {
            w.setRejectReason((String) body.get("rejectReason"));
            User user = w.getUser();
            user.setBalance(user.getBalance().add(w.getAmount()));
            userRepository.save(user);
        }
        withdrawalRepository.save(w);
        return Result.success("处理成功");
    }

    // ======== 子账号管理（仅主管理员） ========

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/sub-accounts")
    public Result<?> subAccounts() {
        return Result.success(subAccountRepository.findAll());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/sub-accounts")
    public Result<String> createSubAccount(@RequestBody Map<String, String> body, Authentication auth) {
        if (subAccountRepository.existsByUsername(body.get("username"))) {
            return Result.error(400, "账号已存在");
        }
        Long adminId = (Long) auth.getPrincipal();
        SubAccount sa = new SubAccount();
        sa.setUsername(body.get("username"));
        sa.setPassword(passwordEncoder.encode(body.get("password")));
        sa.setName(body.get("name"));
        sa.setPermissions(body.get("permissions"));
        userRepository.findById(adminId).ifPresent(sa::setCreator);
        subAccountRepository.save(sa);
        return Result.success("子账号创建成功");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/sub-accounts/{id}")
    public Result<String> updateSubAccount(@PathVariable Long id, @RequestBody Map<String, String> body) {
        SubAccount sa = subAccountRepository.findById(id).orElse(null);
        if (sa == null) return Result.error(404, "账号不存在");
        if (body.containsKey("permissions")) sa.setPermissions(body.get("permissions"));
        if (body.containsKey("name")) sa.setName(body.get("name"));
        subAccountRepository.save(sa);
        return Result.success("更新成功");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/sub-accounts/{id}")
    public Result<String> deleteSubAccount(@PathVariable Long id) {
        SubAccount sa = subAccountRepository.findById(id).orElse(null);
        if (sa == null) return Result.error(404, "账号不存在");
        sa.setStatus(0);
        subAccountRepository.save(sa);
        return Result.success("账号已禁用");
    }

    // ======== 公共信息 ========

    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_content_manage')")
    @PutMapping("/public-content/{type}")
    public Result<String> updateContent(@PathVariable String type, @RequestBody Map<String, String> body) {
        PublicContent content = publicContentRepository.findByType(type).orElseGet(() -> {
            PublicContent c = new PublicContent();
            c.setType(type);
            return c;
        });
        content.setContent(body.get("content"));
        publicContentRepository.save(content);
        return Result.success("更新成功");
    }

    // ======== 数据统计（所有管理员可见） ========

    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {
        return Result.success(Map.of(
                "userCount", userRepository.count(),
                "taskCount", taskRepository.count(),
                "activityCount", activityRepository.count(),
                "commissionTotal", withdrawalRepository.sumApprovedAmount()
        ));
    }
}

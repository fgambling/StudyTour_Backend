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
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskRepository taskRepository;
    private final TaskOrderRepository taskOrderRepository;
    private final UserRepository userRepository;

    @GetMapping
    public Result<Page<Task>> list(Authentication auth,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int size) {
        Long userId = (Long) auth.getPrincipal();
        User user = userRepository.findById(userId).orElseThrow();
        return Result.success(taskRepository.findByRequiredLevelLessThanEqualOrderByCreatedAtDesc(
                user.getLevel(), PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    public Result<Task> detail(@PathVariable Long id) {
        return taskRepository.findById(id)
                .map(Result::success)
                .orElse(Result.error(404, "任务不存在"));
    }

    @PostMapping("/{id}/accept")
    public Result<String> accept(@PathVariable Long id, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        User user = userRepository.findById(userId).orElseThrow();
        Task task = taskRepository.findById(id).orElse(null);
        if (task == null) return Result.error(404, "任务不存在");
        if (task.getStatus() == 2) return Result.error(400, "任务已结束");
        if (user.getLevel() < task.getRequiredLevel()) return Result.error(403, "等级不足");
        if (taskOrderRepository.existsByTaskAndUser(task, user)) return Result.error(400, "已接单");
        if (task.getRequiredCount() != null && task.getAcceptedCount() >= task.getRequiredCount()) {
            return Result.error(400, "任务名额已满");
        }

        TaskOrder order = new TaskOrder();
        order.setTask(task);
        order.setUser(user);
        taskOrderRepository.save(order);

        task.setAcceptedCount(task.getAcceptedCount() + 1);
        taskRepository.save(task);
        return Result.success("接单成功");
    }

    @PostMapping("/orders/{orderId}/submit-proof")
    public Result<String> submitProof(@PathVariable Long orderId,
                                       @RequestBody Map<String, String> body,
                                       Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        TaskOrder order = taskOrderRepository.findById(orderId).orElse(null);
        if (order == null) return Result.error(404, "订单不存在");
        if (!order.getUser().getId().equals(userId)) return Result.error(403, "无权操作");
        order.setProofImageUrl(body.get("proofImageUrl"));
        order.setSubmitRemark(body.get("remark"));
        order.setStatus(1);
        taskOrderRepository.save(order);
        return Result.success("凭证提交成功，等待审核");
    }

    @GetMapping("/my-orders")
    public Result<Page<TaskOrder>> myOrders(Authentication auth,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "10") int size,
                                             @RequestParam(required = false) Integer status) {
        Long userId = (Long) auth.getPrincipal();
        User user = userRepository.findById(userId).orElseThrow();
        if (status != null) {
            return Result.success(taskOrderRepository.findByUserAndStatus(user, status, PageRequest.of(page, size)));
        }
        return Result.success(taskOrderRepository.findByUser(user, PageRequest.of(page, size)));
    }
}

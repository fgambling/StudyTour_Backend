package com.studytour.scheduler;

import com.studytour.entity.Activity;
import com.studytour.entity.Task;
import com.studytour.repository.ActivityRepository;
import com.studytour.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ActivityStatusScheduler {

    private final ActivityRepository activityRepository;
    private final TaskRepository taskRepository;

    /** 每分钟检查活动状态：到开始时间转为进行中，超过结束时间转为已结束 */
    @Scheduled(fixedRate = 60_000)
    public void updateActivityStatuses() {
        LocalDateTime now = LocalDateTime.now();
        List<Activity> all = activityRepository.findAll();
        for (Activity a : all) {
            Integer newStatus = null;
            if (a.getStatus() != 2 && a.getEndTime() != null && now.isAfter(a.getEndTime())) {
                newStatus = 2;
            } else if (a.getStatus() == 0 && a.getStartTime() != null && !now.isBefore(a.getStartTime())) {
                newStatus = 1;
            }
            if (newStatus != null && !newStatus.equals(a.getStatus())) {
                a.setStatus(newStatus);
                activityRepository.save(a);
            }
        }
    }

    /** 每分钟检查任务状态：未开始任务到发布日期后转为进行中（已结束的任务不动） */
    @Scheduled(fixedRate = 60_000)
    public void updateTaskStatuses() {
        LocalDateTime now = LocalDateTime.now();
        List<Task> all = taskRepository.findAll();
        for (Task t : all) {
            if (t.getStatus() != null && t.getStatus() == 0
                    && t.getPublishTime() != null && !now.isBefore(t.getPublishTime())) {
                t.setStatus(1);
                taskRepository.save(t);
            }
        }
    }
}

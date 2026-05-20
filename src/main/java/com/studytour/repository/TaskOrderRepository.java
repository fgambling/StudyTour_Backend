package com.studytour.repository;

import com.studytour.entity.Task;
import com.studytour.entity.TaskOrder;
import com.studytour.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskOrderRepository extends JpaRepository<TaskOrder, Long> {
    boolean existsByTaskAndUser(Task task, User user);
    Page<TaskOrder> findByUser(User user, Pageable pageable);
    Page<TaskOrder> findByUserAndStatus(User user, Integer status, Pageable pageable);
    List<TaskOrder> findByStatus(Integer status);
}

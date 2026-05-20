package com.studytour.repository;

import com.studytour.entity.User;
import com.studytour.entity.Withdrawal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;

public interface WithdrawalRepository extends JpaRepository<Withdrawal, Long> {
    Page<Withdrawal> findByUser(User user, Pageable pageable);
    Page<Withdrawal> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    Page<Withdrawal> findAllByOrderByCreatedAtDesc(Pageable pageable);
    Page<Withdrawal> findByStatusOrderByCreatedAtDesc(Integer status, Pageable pageable);

    @Query("SELECT COALESCE(SUM(w.amount), 0) FROM Withdrawal w WHERE w.status = 1")
    BigDecimal sumApprovedAmount();
}

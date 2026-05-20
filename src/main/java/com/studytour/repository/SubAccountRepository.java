package com.studytour.repository;

import com.studytour.entity.SubAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SubAccountRepository extends JpaRepository<SubAccount, Long> {
    Optional<SubAccount> findByUsername(String username);
    boolean existsByUsername(String username);
}

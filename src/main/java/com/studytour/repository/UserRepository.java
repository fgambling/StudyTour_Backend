package com.studytour.repository;

import com.studytour.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByOpenId(String openId);
    Optional<User> findByPhone(String phone);
    boolean existsByOpenId(String openId);
    long countByRole(String role);
    Page<User> findByStatus(Integer status, Pageable pageable);

    @Query("SELECT u FROM User u WHERE u.status = :status AND (" +
           "LOWER(u.nickname) LIKE LOWER(CONCAT('%',:kw,'%')) OR " +
           "LOWER(u.realName) LIKE LOWER(CONCAT('%',:kw,'%')) OR " +
           "u.phone LIKE CONCAT('%',:kw,'%'))")
    Page<User> searchByStatusAndKeyword(@Param("status") Integer status,
                                        @Param("kw") String keyword,
                                        Pageable pageable);
}

package com.studytour.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "t_user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 64)
    private String openId;

    @Column(length = 50)
    private String realName;

    @Column(length = 50)
    private String department;

    @Column(length = 20)
    private String workNumber;

    @Column(length = 20)
    private String phone;

    @Column(length = 100)
    private String email;

    @Column(length = 100)
    private String password;

    @Column(length = 100)
    private String nickname;

    @Column(length = 255)
    private String avatar;

    @Column(length = 20)
    private String miniId;

    /** 等级: 1青铜 2黄金 3钻石 4荣耀 5王者 */
    @Column(nullable = false)
    private Integer level = 1;

    @Column(precision = 10, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    /** 状态: 0待审核 1正常 2禁用 */
    @Column(nullable = false)
    private Integer status = 0;

    /** 角色: user/admin/sub_admin */
    @Column(length = 20)
    private String role = "user";

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

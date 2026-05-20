package com.studytour.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "t_task")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    /** 佣金 */
    @Column(precision = 10, scale = 2)
    private BigDecimal commission = BigDecimal.ZERO;

    /** 学段 */
    @Column(length = 50)
    private String stage;

    /** 所需最低等级 */
    private Integer requiredLevel = 1;

    /** 人数要求 */
    private Integer requiredCount;

    /** 已接单数 */
    private Integer acceptedCount = 0;

    /** 发布时间 */
    private LocalDateTime publishTime;

    /** 状态: 0未开始 1进行中 2已结束 */
    @Column(nullable = false)
    private Integer status = 0;

    /** 是否需要上传凭证 */
    private Boolean requireProof = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id")
    private User creator;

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

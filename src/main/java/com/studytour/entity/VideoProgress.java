package com.studytour.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "t_video_progress",
       uniqueConstraints = @UniqueConstraint(columnNames = {"video_id", "user_id"}))
public class VideoProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "video_id", nullable = false)
    private Video video;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** 已观看时长（秒） */
    private Integer watchedSeconds = 0;

    /** 是否已完成（观看完整视频） */
    private Boolean completed = false;

    /** 是否已获得学分 */
    private Boolean creditGranted = false;

    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

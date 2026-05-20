package com.studytour.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "t_question")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_id", nullable = false)
    private Exam exam;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false, length = 255)
    private String optionA;

    @Column(nullable = false, length = 255)
    private String optionB;

    @Column(length = 255)
    private String optionC;

    @Column(length = 255)
    private String optionD;

    /** 正确答案: A/B/C/D */
    @Column(nullable = false, length = 1)
    private String correctAnswer;

    /** 分值 */
    private Integer score = 10;

    private Integer sortOrder = 0;
}

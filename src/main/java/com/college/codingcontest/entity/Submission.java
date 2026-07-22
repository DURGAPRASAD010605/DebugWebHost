package com.college.codingcontest.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "submission")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Submission {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "participant_id", nullable = false)
    private Participant participant;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;
    
    @Column(nullable = false, length = 20)
    private String language;
    
    @Column(name = "source_code", nullable = false, columnDefinition = "TEXT")
    private String sourceCode;
    
    @Column(name = "submission_time")
    private LocalDateTime submissionTime;
    
    @Column(name = "execution_time", precision = 10, scale = 3)
    private BigDecimal executionTime;
    
    @Column(name = "memory_usage")
    private Integer memoryUsage;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Verdict verdict;
    
    @Column(name = "score_awarded")
    private Integer scoreAwarded = 0;
    
    @Column(name = "test_cases_passed")
    private Integer testCasesPassed = 0;
    
    @Column(name = "total_test_cases")
    private Integer totalTestCases = 0;
    
    @PrePersist
    protected void onCreate() {
        submissionTime = LocalDateTime.now();
    }
    
    public enum Verdict {
        ACCEPTED,
        WRONG_ANSWER,
        COMPILATION_ERROR,
        RUNTIME_ERROR,
        TIME_LIMIT_EXCEEDED,
        MEMORY_LIMIT_EXCEEDED,
        PENDING
    }
}

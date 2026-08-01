package com.college.codingcontest.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "leaderboard", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"participant_id"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Leaderboard {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "participant_id", nullable = false)
    private Participant participant;
    
    @Column(name = "ranking")
    private Integer ranking;
    
    @Column(name = "total_score", nullable = false)
    private Integer totalScore;
    
    @Column(name = "solved_questions", nullable = false)
    private Integer solvedQuestions;
    
    private Integer penalty = 0;
    
    @Column(name = "last_submission_time")
    private LocalDateTime lastSubmissionTime;
    
    @Column(length = 20)
    private String language;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

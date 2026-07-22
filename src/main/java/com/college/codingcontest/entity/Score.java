package com.college.codingcontest.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "score", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"participant_id", "question_id"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Score {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "participant_id", nullable = false)
    private Participant participant;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;
    
    @Column(name = "best_score")
    private Integer bestScore = 0;
    
    private Integer attempts = 0;
    
    @Column(name = "last_submission_time")
    private LocalDateTime lastSubmissionTime;
    
    private Boolean solved = false;
    
    @PreUpdate
    protected void onUpdate() {
        lastSubmissionTime = LocalDateTime.now();
    }
}

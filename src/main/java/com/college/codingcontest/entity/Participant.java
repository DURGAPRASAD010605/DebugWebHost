package com.college.codingcontest.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "participant")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Participant {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "participant_id", unique = true, nullable = false, length = 50)
    private String participantId;
    
    @Column(name = "student_name", nullable = false, length = 100)
    private String studentName;
    
    @Column(length = 50)
    private String department;
    
    private Integer year;
    
    private String email;
    
    @Column(name = "language_selected", length = 20)
    private String languageSelected;
    
    @Column(name = "current_score")
    private Integer currentScore = 0;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "current_status", length = 20)
    private ParticipantStatus currentStatus = ParticipantStatus.NOT_STARTED;
    
    @Column(name = "online_status")
    private Boolean onlineStatus = false;
    
    private Boolean enabled = true;
    
    @Column(name = "contest_start_time")
    private LocalDateTime contestStartTime;
    
    @Column(name = "contest_end_time")
    private LocalDateTime contestEndTime;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public enum ParticipantStatus {
        NOT_STARTED,
        IN_PROGRESS,
        COMPLETED,
        DISQUALIFIED
    }
}

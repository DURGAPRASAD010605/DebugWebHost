package com.college.codingcontest.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantLoginResponse {
    
    private String sessionToken;
    private String participantId;
    private String studentName;
    private String languageSelected;
    private String currentStatus;
    private Integer currentScore;
}

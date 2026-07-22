package com.college.codingcontest.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantLoginRequest {
    
    @NotBlank(message = "Participant ID is required")
    private String participantId;
}

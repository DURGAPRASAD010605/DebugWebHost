package com.college.codingcontest.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubmitCodeResponse {
    
    private boolean success;
    private Long submissionId;
    private String verdict;
    private Integer scoreAwarded;
    private Integer testCasesPassed;
    private Integer totalTestCases;
    private Double executionTime;
    private Integer memoryUsage;
    private String error;
    private Integer newTotalScore;
}

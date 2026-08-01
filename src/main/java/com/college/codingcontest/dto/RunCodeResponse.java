package com.college.codingcontest.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RunCodeResponse {
    
    private boolean success;
    private String output;
    private String error;
    private Double executionTime;
    private Integer memoryUsage;
    private List<TestCaseResult> testCaseResults;
    private Integer testCasesPassed;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TestCaseResult {
        private Integer testCaseId;
        private boolean passed;
        private String expectedOutput;
        private String actualOutput;
        private String error;
        private Double executionTime;
        private Integer memoryUsage;
    }
}

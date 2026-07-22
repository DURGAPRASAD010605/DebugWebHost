package com.college.codingcontest.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class Judge0Service {
    
    @Value("${judge0.api.url}")
    private String judge0ApiUrl;
    
    @Value("${judge0.api.key}")
    private String judge0ApiKey;
    
    @Value("${judge0.api.timeout}")
    private int timeout;
    
    private final RestTemplate restTemplate = new RestTemplate();
    
    private static final Map<String, Integer> LANGUAGE_MAP = Map.of(
            "C", 43,
            "JAVA", 62,
            "PYTHON", 71
    );
    
    public ExecutionResult executeCode(String sourceCode, String language, String input, 
                                      int timeLimit, int memoryLimit) {
        try {
            int languageId = LANGUAGE_MAP.getOrDefault(language.toUpperCase(), 71);
            
            // Create submission
            Map<String, Object> submissionRequest = new HashMap<>();
            submissionRequest.put("source_code", sourceCode);
            submissionRequest.put("language_id", languageId);
            submissionRequest.put("stdin", input);
            submissionRequest.put("cpu_time_limit", timeLimit);
            submissionRequest.put("memory_limit", memoryLimit);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-RapidAPI-Key", judge0ApiKey);
            headers.set("X-RapidAPI-Host", "judge0-ce.p.rapidapi.com");
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(submissionRequest, headers);
            
            // Submit to Judge0
            Map<String, Object> response = restTemplate.postForObject(
                    judge0ApiUrl + "/submissions", 
                    entity, 
                    Map.class
            );
            
            if (response == null || !response.containsKey("token")) {
                return new ExecutionResult(null, "Failed to submit code to Judge0", null, null);
            }
            
            String token = (String) response.get("token");
            
            // Poll for result
            return getSubmissionResult(token, headers);
            
        } catch (Exception e) {
            return new ExecutionResult(null, "Error executing code: " + e.getMessage(), null, null);
        }
    }
    
    private ExecutionResult getSubmissionResult(String token, HttpHeaders headers) {
        int maxAttempts = timeout / 1000;
        int attempts = 0;
        
        while (attempts < maxAttempts) {
            try {
                HttpEntity<Void> entity = new HttpEntity<>(headers);
                
                Map<String, Object> response = restTemplate.exchange(
                        judge0ApiUrl + "/submissions/" + token,
                        HttpMethod.GET,
                        entity,
                        Map.class
                ).getBody();
                
                if (response == null) {
                    return new ExecutionResult(null, "No response from Judge0", null, null);
                }
                
                String status = (String) ((Map) response.get("status")).get("id");
                
                // Status IDs: 1=In Queue, 2=Processing, 3=Accepted
                if (status.equals("1") || status.equals("2")) {
                    TimeUnit.MILLISECONDS.sleep(500);
                    attempts++;
                    continue;
                }
                
                // Process result
                String statusDescription = (String) ((Map) response.get("status")).get("description");
                String stdout = (String) response.get("stdout");
                String stderr = (String) response.get("stderr");
                String compileOutput = (String) response.get("compile_output");
                Double cpuTime = ((Number) response.get("cpu_time")).doubleValue();
                Integer memory = ((Number) response.get("memory")).intValue();
                
                if (statusDescription.equals("Accepted")) {
                    return new ExecutionResult(stdout, null, cpuTime, memory);
                } else if (statusDescription.equals("Compilation Error")) {
                    return new ExecutionResult(null, "Compilation Error: " + compileOutput, null, null);
                } else if (statusDescription.equals("Runtime Error")) {
                    return new ExecutionResult(null, "Runtime Error: " + stderr, null, null);
                } else if (statusDescription.equals("Time Limit Exceeded")) {
                    return new ExecutionResult(null, "Time Limit Exceeded", null, null);
                } else if (statusDescription.equals("Memory Limit Exceeded")) {
                    return new ExecutionResult(null, "Memory Limit Exceeded", null, null);
                } else if (statusDescription.equals("Wrong Answer")) {
                    return new ExecutionResult(stdout, "Wrong Answer", cpuTime, memory);
                } else {
                    return new ExecutionResult(null, statusDescription, null, null);
                }
                
            } catch (Exception e) {
                return new ExecutionResult(null, "Error getting result: " + e.getMessage(), null, null);
            }
        }
        
        return new ExecutionResult(null, "Timeout waiting for execution result", null, null);
    }
    
    public static class ExecutionResult {
        private final String output;
        private final String error;
        private final Double executionTime;
        private final Integer memoryUsage;
        
        public ExecutionResult(String output, String error, Double executionTime, Integer memoryUsage) {
            this.output = output;
            this.error = error;
            this.executionTime = executionTime;
            this.memoryUsage = memoryUsage;
        }
        
        public String getOutput() {
            return output;
        }
        
        public String getError() {
            return error;
        }
        
        public Double getExecutionTime() {
            return executionTime;
        }
        
        public Integer getMemoryUsage() {
            return memoryUsage;
        }
    }
}

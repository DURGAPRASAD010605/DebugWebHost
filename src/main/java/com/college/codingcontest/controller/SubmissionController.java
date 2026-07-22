package com.college.codingcontest.controller;

import com.college.codingcontest.dto.RunCodeRequest;
import com.college.codingcontest.dto.RunCodeResponse;
import com.college.codingcontest.dto.SubmitCodeRequest;
import com.college.codingcontest.dto.SubmitCodeResponse;
import com.college.codingcontest.entity.Submission;
import com.college.codingcontest.service.SubmissionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/submission")
@CrossOrigin(origins = "*")
public class SubmissionController {
    
    @Autowired
    private SubmissionService submissionService;
    
    @PostMapping("/run")
    public ResponseEntity<RunCodeResponse> runCode(
            @RequestHeader("X-Session-Token") String sessionToken,
            @Valid @RequestBody RunCodeRequest request) {
        // Extract participantId from session
        Long participantId = 1L; // This should come from session validation
        RunCodeResponse response = submissionService.runCode(request, participantId);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/submit")
    public ResponseEntity<SubmitCodeResponse> submitCode(
            @RequestHeader("X-Session-Token") String sessionToken,
            @Valid @RequestBody SubmitCodeRequest request) {
        // Extract participantId from session
        Long participantId = 1L; // This should come from session validation
        SubmitCodeResponse response = submissionService.submitCode(request, participantId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/participant/{participantId}")
    public ResponseEntity<List<Submission>> getSubmissionsByParticipant(@PathVariable Long participantId) {
        List<Submission> submissions = submissionService.getSubmissionsByParticipant(participantId);
        return ResponseEntity.ok(submissions);
    }
    
    @GetMapping("/question/{questionId}")
    public ResponseEntity<List<Submission>> getSubmissionsByQuestion(@PathVariable Long questionId) {
        List<Submission> submissions = submissionService.getSubmissionsByQuestion(questionId);
        return ResponseEntity.ok(submissions);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Submission> getSubmissionById(@PathVariable Long id) {
        Submission submission = submissionService.getSubmissionById(id);
        return ResponseEntity.ok(submission);
    }
    
    @GetMapping("/stats/verdict/{verdict}")
    public ResponseEntity<Long> countByVerdict(@PathVariable String verdict) {
        Submission.Verdict verdictEnum = Submission.Verdict.valueOf(verdict.toUpperCase());
        long count = submissionService.countByVerdict(verdictEnum);
        return ResponseEntity.ok(count);
    }
    
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getSubmissionStats() {
        Map<String, Long> stats = Map.of(
                "accepted", submissionService.countByVerdict(Submission.Verdict.ACCEPTED),
                "wrongAnswer", submissionService.countByVerdict(Submission.Verdict.WRONG_ANSWER),
                "compilationError", submissionService.countByVerdict(Submission.Verdict.COMPILATION_ERROR),
                "runtimeError", submissionService.countByVerdict(Submission.Verdict.RUNTIME_ERROR),
                "timeLimitExceeded", submissionService.countByVerdict(Submission.Verdict.TIME_LIMIT_EXCEEDED)
        );
        return ResponseEntity.ok(stats);
    }
}

package com.college.codingcontest.controller;

import com.college.codingcontest.dto.QuestionDTO;
import com.college.codingcontest.entity.Question;
import com.college.codingcontest.entity.TestCase;
import com.college.codingcontest.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
@CrossOrigin(origins = "*")
public class QuestionController {
    
    @Autowired
    private QuestionService questionService;
    
    @GetMapping("/contest/{contestId}")
    public ResponseEntity<List<Question>> getQuestionsByContest(@PathVariable Long contestId) {
        List<Question> questions = questionService.getQuestionsByContest(contestId);
        return ResponseEntity.ok(questions);
    }
    
    @GetMapping("/contest/{contestId}/dto")
    public ResponseEntity<List<QuestionDTO>> getQuestionDTOsByContest(
            @PathVariable Long contestId,
            @RequestHeader(value = "X-Session-Token", required = false) String sessionToken) {
        Long participantId = null;
        // Extract participantId from session if needed
        List<QuestionDTO> questions = questionService.getQuestionDTOsByContest(contestId, participantId);
        return ResponseEntity.ok(questions);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Question> getQuestionById(@PathVariable Long id) {
        Question question = questionService.getQuestionById(id);
        return ResponseEntity.ok(question);
    }
    
    @GetMapping("/{id}/dto")
    public ResponseEntity<QuestionDTO> getQuestionDTOById(
            @PathVariable Long id,
            @RequestHeader(value = "X-Session-Token", required = false) String sessionToken) {
        Long participantId = null;
        // Extract participantId from session if needed
        QuestionDTO question = questionService.getQuestionDTOById(id, participantId);
        return ResponseEntity.ok(question);
    }
    
    @PostMapping("/create")
    public ResponseEntity<Question> createQuestion(@RequestBody Question question) {
        Question created = questionService.createQuestion(question);
        return ResponseEntity.ok(created);
    }
    
    @PutMapping("/update/{id}")
    public ResponseEntity<Question> updateQuestion(@PathVariable Long id, @RequestBody Question question) {
        Question updated = questionService.updateQuestion(id, question);
        return ResponseEntity.ok(updated);
    }
    
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/{questionId}/testcases")
    public ResponseEntity<List<TestCase>> getTestCases(@PathVariable Long questionId) {
        List<TestCase> testCases = questionService.getTestCasesByQuestion(questionId);
        return ResponseEntity.ok(testCases);
    }
    
    @GetMapping("/{questionId}/testcases/sample")
    public ResponseEntity<List<TestCase>> getSampleTestCases(@PathVariable Long questionId) {
        List<TestCase> testCases = questionService.getSampleTestCases(questionId);
        return ResponseEntity.ok(testCases);
    }
    
    @PostMapping("/testcases/create")
    public ResponseEntity<TestCase> createTestCase(@RequestBody TestCase testCase) {
        TestCase created = questionService.createTestCase(testCase);
        return ResponseEntity.ok(created);
    }
    
    @PutMapping("/testcases/update/{id}")
    public ResponseEntity<TestCase> updateTestCase(@PathVariable Long id, @RequestBody TestCase testCase) {
        TestCase updated = questionService.updateTestCase(id, testCase);
        return ResponseEntity.ok(updated);
    }
    
    @DeleteMapping("/testcases/delete/{id}")
    public ResponseEntity<Void> deleteTestCase(@PathVariable Long id) {
        questionService.deleteTestCase(id);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/contest/{contestId}/count")
    public ResponseEntity<Long> getTotalQuestions(@PathVariable Long contestId) {
        long count = questionService.getTotalQuestions(contestId);
        return ResponseEntity.ok(count);
    }
}

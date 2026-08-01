package com.college.codingcontest.service;

import com.college.codingcontest.dto.RunCodeRequest;
import com.college.codingcontest.dto.RunCodeResponse;
import com.college.codingcontest.dto.SubmitCodeRequest;
import com.college.codingcontest.dto.SubmitCodeResponse;
import com.college.codingcontest.entity.Participant;
import com.college.codingcontest.entity.Question;
import com.college.codingcontest.entity.Score;
import com.college.codingcontest.entity.Submission;
import com.college.codingcontest.entity.TestCase;
import com.college.codingcontest.repository.ParticipantRepository;
import com.college.codingcontest.repository.QuestionRepository;
import com.college.codingcontest.repository.ScoreRepository;
import com.college.codingcontest.repository.SubmissionRepository;
import com.college.codingcontest.repository.TestCaseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class SubmissionService {
    
    @Autowired
    private SubmissionRepository submissionRepository;
    
    @Autowired
    private ParticipantRepository participantRepository;
    
    @Autowired
    private QuestionRepository questionRepository;
    
    @Autowired
    private TestCaseRepository testCaseRepository;
    
    @Autowired
    private ScoreRepository scoreRepository;
    
    @Autowired
    private Judge0Service judge0Service;
    
    public RunCodeResponse runCode(RunCodeRequest request, Long participantId) {
        Participant participant = participantRepository.findById(participantId)
                .orElseThrow(() -> new RuntimeException("Participant not found"));
        
        Question question = questionRepository.findById(request.getQuestionId())
                .orElseThrow(() -> new RuntimeException("Question not found"));
        
        List<TestCase> sampleTestCases = testCaseRepository.findByQuestionIdAndVisibility(
                request.getQuestionId(), TestCase.Visibility.SAMPLE);
        
        RunCodeResponse response = new RunCodeResponse();
        response.setTestCaseResults(new ArrayList<>());
        
        int passed = 0;
        for (TestCase testCase : sampleTestCases) {
            RunCodeResponse.TestCaseResult result = executeTestCase(
                    request.getSourceCode(), 
                    request.getLanguage(), 
                    testCase,
                    question.getTimeLimitSeconds(),
                    question.getMemoryLimitMb()
            );
            response.getTestCaseResults().add(result);
            if (result.isPassed()) {
                passed++;
            }
        }
        
        response.setSuccess(passed == sampleTestCases.size());
        response.setTestCasesPassed(passed);
        
        return response;
    }
    
    @Transactional
    public SubmitCodeResponse submitCode(SubmitCodeRequest request, Long participantId) {
        Participant participant = participantRepository.findById(participantId)
                .orElseThrow(() -> new RuntimeException("Participant not found"));
        
        Question question = questionRepository.findById(request.getQuestionId())
                .orElseThrow(() -> new RuntimeException("Question not found"));
        
        List<TestCase> allTestCases = testCaseRepository.findByQuestionIdOrderByVisibilityAsc(
                request.getQuestionId());
        
        Submission submission = new Submission();
        submission.setParticipant(participant);
        submission.setQuestion(question);
        submission.setLanguage(request.getLanguage());
        submission.setSourceCode(request.getSourceCode());
        submission.setVerdict(Submission.Verdict.PENDING);
        submission.setTotalTestCases(allTestCases.size());
        
        int passed = 0;
        BigDecimal totalExecutionTime = BigDecimal.ZERO;
        int maxMemoryUsage = 0;
        boolean compilationError = false;
        boolean runtimeError = false;
        boolean timeLimitExceeded = false;
        boolean memoryLimitExceeded = false;
        
        for (TestCase testCase : allTestCases) {
            RunCodeResponse.TestCaseResult result = executeTestCase(
                    request.getSourceCode(),
                    request.getLanguage(),
                    testCase,
                    question.getTimeLimitSeconds(),
                    question.getMemoryLimitMb()
            );
            
            if (result.getError() != null && result.getError().contains("Compilation Error")) {
                compilationError = true;
                break;
            }
            
            if (result.getError() != null && result.getError().contains("Runtime Error")) {
                runtimeError = true;
            }
            
            if (result.getError() != null && result.getError().contains("Time Limit Exceeded")) {
                timeLimitExceeded = true;
            }
            
            if (result.getError() != null && result.getError().contains("Memory Limit Exceeded")) {
                memoryLimitExceeded = true;
            }
            
            if (result.isPassed()) {
                passed++;
            }
            
            if (result.getExecutionTime() != null) {
                totalExecutionTime = totalExecutionTime.add(BigDecimal.valueOf(result.getExecutionTime()));
            }
            
            if (result.getMemoryUsage() != null && result.getMemoryUsage() > maxMemoryUsage) {
                maxMemoryUsage = result.getMemoryUsage();
            }
        }
        
        submission.setTestCasesPassed(passed);
        
        if (compilationError) {
            submission.setVerdict(Submission.Verdict.COMPILATION_ERROR);
            submission.setScoreAwarded(0);
        } else if (timeLimitExceeded) {
            submission.setVerdict(Submission.Verdict.TIME_LIMIT_EXCEEDED);
            submission.setScoreAwarded(0);
        } else if (memoryLimitExceeded) {
            submission.setVerdict(Submission.Verdict.MEMORY_LIMIT_EXCEEDED);
            submission.setScoreAwarded(0);
        } else if (runtimeError) {
            submission.setVerdict(Submission.Verdict.RUNTIME_ERROR);
            submission.setScoreAwarded(0);
        } else if (passed == allTestCases.size()) {
            submission.setVerdict(Submission.Verdict.ACCEPTED);
            submission.setScoreAwarded(question.getPositiveMarks());
        } else {
            submission.setVerdict(Submission.Verdict.WRONG_ANSWER);
            submission.setScoreAwarded(question.getNegativeMarks());
        }
        
        if (passed > 0) {
            submission.setExecutionTime(totalExecutionTime.divide(BigDecimal.valueOf(passed), 3, BigDecimal.ROUND_HALF_UP));
            submission.setMemoryUsage(maxMemoryUsage);
        }
        
        Submission savedSubmission = submissionRepository.save(submission);
        
        // Update score
        updateScore(participantId, question.getId(), savedSubmission);
        
        // Update participant total score
        updateParticipantTotalScore(participantId);
        
        SubmitCodeResponse response = new SubmitCodeResponse();
        response.setSuccess(submission.getVerdict() == Submission.Verdict.ACCEPTED);
        response.setSubmissionId(savedSubmission.getId());
        response.setVerdict(submission.getVerdict().name());
        response.setScoreAwarded(submission.getScoreAwarded());
        response.setTestCasesPassed(passed);
        response.setTotalTestCases(allTestCases.size());
        response.setExecutionTime(submission.getExecutionTime() != null ? submission.getExecutionTime().doubleValue() : null);
        response.setMemoryUsage(submission.getMemoryUsage());
        response.setNewTotalScore(participant.getCurrentScore());
        
        return response;
    }
    
    private RunCodeResponse.TestCaseResult executeTestCase(String sourceCode, String language, 
                                                           TestCase testCase, int timeLimit, int memoryLimit) {
        RunCodeResponse.TestCaseResult result = new RunCodeResponse.TestCaseResult();
        result.setTestCaseId(testCase.getId().intValue());
        
        try {
            Judge0Service.ExecutionResult execResult = judge0Service.executeCode(
                    sourceCode, 
                    language, 
                    testCase.getInputData(), 
                    timeLimit, 
                    memoryLimit
            );
            
            if (execResult.getError() != null) {
                result.setPassed(false);
                result.setError(execResult.getError());
                result.setExpectedOutput(testCase.getExpectedOutput());
                result.setActualOutput(execResult.getOutput());
            } else {
                String actualOutput = execResult.getOutput().trim();
                String expectedOutput = testCase.getExpectedOutput().trim();
                
                result.setPassed(actualOutput.equals(expectedOutput));
                result.setExpectedOutput(expectedOutput);
                result.setActualOutput(actualOutput);
                result.setExecutionTime(execResult.getExecutionTime());
                result.setMemoryUsage(execResult.getMemoryUsage());
            }
        } catch (Exception e) {
            result.setPassed(false);
            result.setError("Execution error: " + e.getMessage());
        }
        
        return result;
    }
    
    private void updateScore(Long participantId, Long questionId, Submission submission) {
        Optional<Score> scoreOpt = scoreRepository.findByParticipantIdAndQuestionId(participantId, questionId);
        
        Score score;
        if (scoreOpt.isPresent()) {
            score = scoreOpt.get();
            score.setAttempts(score.getAttempts() + 1);
            
            // Update best score if this submission is better
            if (submission.getScoreAwarded() > score.getBestScore()) {
                score.setBestScore(submission.getScoreAwarded());
            }
            
            // Mark as solved if accepted
            if (submission.getVerdict() == Submission.Verdict.ACCEPTED) {
                score.setSolved(true);
            }
        } else {
            score = new Score();
            score.setParticipant(participantRepository.findById(participantId).orElseThrow());
            score.setQuestion(questionRepository.findById(questionId).orElseThrow());
            score.setAttempts(1);
            score.setBestScore(submission.getScoreAwarded());
            score.setSolved(submission.getVerdict() == Submission.Verdict.ACCEPTED);
        }
        
        scoreRepository.save(score);
    }
    
    private void updateParticipantTotalScore(Long participantId) {
        List<Score> scores = scoreRepository.findByParticipantId(participantId);
        int totalScore = scores.stream().mapToInt(Score::getBestScore).sum();
        
        Participant participant = participantRepository.findById(participantId).orElseThrow();
        participant.setCurrentScore(totalScore);
        participantRepository.save(participant);
    }
    
    public List<Submission> getSubmissionsByParticipant(Long participantId) {
        return submissionRepository.findByParticipantIdOrderBySubmissionTimeDesc(participantId);
    }
    
    public List<Submission> getSubmissionsByQuestion(Long questionId) {
        return submissionRepository.findByQuestionIdOrderBySubmissionTimeDesc(questionId);
    }
    
    public Submission getSubmissionById(Long id) {
        return submissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Submission not found"));
    }
    
    public long countByVerdict(Submission.Verdict verdict) {
        return submissionRepository.countByVerdict(verdict);
    }
}

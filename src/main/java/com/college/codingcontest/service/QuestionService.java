package com.college.codingcontest.service;

import com.college.codingcontest.dto.QuestionDTO;
import com.college.codingcontest.entity.Question;
import com.college.codingcontest.entity.TestCase;
import com.college.codingcontest.repository.QuestionRepository;
import com.college.codingcontest.repository.TestCaseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class QuestionService {
    
    @Autowired
    private QuestionRepository questionRepository;
    
    @Autowired
    private TestCaseRepository testCaseRepository;
    
    public List<Question> getQuestionsByContest(Long contestId) {
        return questionRepository.findByContestIdOrderByQuestionOrderAsc(contestId);
    }
    
    public Question getQuestionById(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found"));
    }
    
    public QuestionDTO getQuestionDTOById(Long id, Long participantId) {
        Question question = getQuestionById(id);
        QuestionDTO dto = convertToDTO(question);
        
        // Check if participant has solved this question
        // This would require ScoreRepository integration
        // For now, set solved to false
        dto.setSolved(false);
        
        return dto;
    }
    
    public List<QuestionDTO> getQuestionDTOsByContest(Long contestId, Long participantId) {
        List<Question> questions = getQuestionsByContest(contestId);
        return questions.stream()
                .map(q -> {
                    QuestionDTO dto = convertToDTO(q);
                    dto.setSolved(false);
                    return dto;
                })
                .collect(Collectors.toList());
    }
    
    public Question createQuestion(Question question) {
        return questionRepository.save(question);
    }
    
    public Question updateQuestion(Long id, Question question) {
        Question existing = questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found"));
        
        if (question.getTitle() != null) {
            existing.setTitle(question.getTitle());
        }
        if (question.getDescription() != null) {
            existing.setDescription(question.getDescription());
        }
        if (question.getDifficulty() != null) {
            existing.setDifficulty(question.getDifficulty());
        }
        if (question.getInputFormat() != null) {
            existing.setInputFormat(question.getInputFormat());
        }
        if (question.getOutputFormat() != null) {
            existing.setOutputFormat(question.getOutputFormat());
        }
        if (question.getConstraints() != null) {
            existing.setConstraints(question.getConstraints());
        }
        if (question.getExamples() != null) {
            existing.setExamples(question.getExamples());
        }
        if (question.getExplanation() != null) {
            existing.setExplanation(question.getExplanation());
        }
        if (question.getPositiveMarks() != null) {
            existing.setPositiveMarks(question.getPositiveMarks());
        }
        if (question.getNegativeMarks() != null) {
            existing.setNegativeMarks(question.getNegativeMarks());
        }
        if (question.getTimeLimitSeconds() != null) {
            existing.setTimeLimitSeconds(question.getTimeLimitSeconds());
        }
        if (question.getMemoryLimitMb() != null) {
            existing.setMemoryLimitMb(question.getMemoryLimitMb());
        }
        if (question.getQuestionOrder() != null) {
            existing.setQuestionOrder(question.getQuestionOrder());
        }
        
        return questionRepository.save(existing);
    }
    
    public void deleteQuestion(Long id) {
        questionRepository.deleteById(id);
    }
    
    @Transactional
    public Question createQuestionWithTestCases(Question question, List<TestCase> testCases) {
        Question savedQuestion = questionRepository.save(question);
        for (TestCase testCase : testCases) {
            testCase.setQuestion(savedQuestion);
            testCaseRepository.save(testCase);
        }
        return savedQuestion;
    }
    
    public List<TestCase> getTestCasesByQuestion(Long questionId) {
        return testCaseRepository.findByQuestionIdOrderByVisibilityAsc(questionId);
    }
    
    public List<TestCase> getSampleTestCases(Long questionId) {
        return testCaseRepository.findByQuestionIdAndVisibility(
                questionId, TestCase.Visibility.SAMPLE);
    }
    
    public List<TestCase> getHiddenTestCases(Long questionId) {
        return testCaseRepository.findByQuestionIdAndVisibility(
                questionId, TestCase.Visibility.HIDDEN);
    }
    
    public TestCase createTestCase(TestCase testCase) {
        return testCaseRepository.save(testCase);
    }
    
    public TestCase updateTestCase(Long id, TestCase testCase) {
        TestCase existing = testCaseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test case not found"));
        
        if (testCase.getInputData() != null) {
            existing.setInputData(testCase.getInputData());
        }
        if (testCase.getExpectedOutput() != null) {
            existing.setExpectedOutput(testCase.getExpectedOutput());
        }
        if (testCase.getVisibility() != null) {
            existing.setVisibility(testCase.getVisibility());
        }
        if (testCase.getWeight() != null) {
            existing.setWeight(testCase.getWeight());
        }
        
        return testCaseRepository.save(existing);
    }
    
    public void deleteTestCase(Long id) {
        testCaseRepository.deleteById(id);
    }
    
    public long getTotalQuestions(Long contestId) {
        return questionRepository.countByContestId(contestId);
    }
    
    private QuestionDTO convertToDTO(Question question) {
        QuestionDTO dto = new QuestionDTO();
        dto.setId(question.getId());
        dto.setTitle(question.getTitle());
        dto.setDifficulty(question.getDifficulty());
        dto.setDescription(question.getDescription());
        dto.setInputFormat(question.getInputFormat());
        dto.setOutputFormat(question.getOutputFormat());
        dto.setConstraints(question.getConstraints());
        dto.setExamples(question.getExamples());
        dto.setExplanation(question.getExplanation());
        dto.setPositiveMarks(question.getPositiveMarks());
        dto.setNegativeMarks(question.getNegativeMarks());
        dto.setTimeLimitSeconds(question.getTimeLimitSeconds());
        dto.setMemoryLimitMb(question.getMemoryLimitMb());
        dto.setQuestionOrder(question.getQuestionOrder());
        return dto;
    }
}

package com.college.codingcontest.repository;

import com.college.codingcontest.entity.TestCase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TestCaseRepository extends JpaRepository<TestCase, Long> {
    
    List<TestCase> findByQuestionIdOrderByVisibilityAsc(Long questionId);
    
    List<TestCase> findByQuestionIdAndVisibility(Long questionId, TestCase.Visibility visibility);
    
    List<TestCase> findByQuestionIdAndVisibilityIn(Long questionId, List<TestCase.Visibility> visibilities);
    
    long countByQuestionId(Long questionId);
    
    long countByQuestionIdAndVisibility(Long questionId, TestCase.Visibility visibility);
}

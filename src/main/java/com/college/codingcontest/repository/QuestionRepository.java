package com.college.codingcontest.repository;

import com.college.codingcontest.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    
    List<Question> findByContestIdOrderByQuestionOrderAsc(Long contestId);
    
    List<Question> findByContestIdAndDifficultyOrderByQuestionOrderAsc(Long contestId, Question.Difficulty difficulty);
    
    Optional<Question> findByContestIdAndQuestionOrder(Long contestId, Integer order);
    
    List<Question> findByContestId(Long contestId);
    
    long countByContestId(Long contestId);
}

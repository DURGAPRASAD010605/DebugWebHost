package com.college.codingcontest.repository;

import com.college.codingcontest.entity.Score;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ScoreRepository extends JpaRepository<Score, Long> {
    
    Optional<Score> findByParticipantIdAndQuestionId(Long participantId, Long questionId);
    
    List<Score> findByParticipantId(Long participantId);
    
    List<Score> findByQuestionId(Long questionId);
    
    List<Score> findByParticipantIdAndSolvedTrue(Long participantId);
    
    long countByParticipantIdAndSolvedTrue(Long participantId);
    
    long countByQuestionIdAndSolvedTrue(Long questionId);
}

package com.college.codingcontest.repository;

import com.college.codingcontest.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    
    List<Submission> findByParticipantIdOrderBySubmissionTimeDesc(Long participantId);
    
    List<Submission> findByParticipantIdAndQuestionIdOrderBySubmissionTimeDesc(Long participantId, Long questionId);
    
    List<Submission> findByQuestionIdOrderBySubmissionTimeDesc(Long questionId);
    
    Optional<Submission> findFirstByParticipantIdAndQuestionIdOrderBySubmissionTimeDesc(Long participantId, Long questionId);
    
    List<Submission> findByVerdict(Submission.Verdict verdict);
    
    List<Submission> findByParticipantIdAndVerdict(Long participantId, Submission.Verdict verdict);
    
    long countByVerdict(Submission.Verdict verdict);
    
    long countByParticipantId(Long participantId);
    
    long countByQuestionId(Long questionId);
}

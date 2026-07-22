package com.college.codingcontest.repository;

import com.college.codingcontest.entity.Participant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ParticipantRepository extends JpaRepository<Participant, Long> {
    
    Optional<Participant> findByParticipantId(String participantId);
    
    boolean existsByParticipantId(String participantId);
    
    List<Participant> findByEnabledTrue();
    
    List<Participant> findByOnlineStatusTrue();
    
    List<Participant> findByEnabledTrueOrderByCurrentScoreDesc();
    
    List<Participant> findByCurrentStatus(Participant.ParticipantStatus status);
    
    long countByOnlineStatusTrue();
    
    long countByEnabledTrue();
}

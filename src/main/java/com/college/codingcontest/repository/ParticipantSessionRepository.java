package com.college.codingcontest.repository;

import com.college.codingcontest.entity.ParticipantSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ParticipantSessionRepository extends JpaRepository<ParticipantSession, Long> {
    
    Optional<ParticipantSession> findBySessionToken(String sessionToken);
    
    List<ParticipantSession> findByParticipantId(Long participantId);
    
    Optional<ParticipantSession> findFirstByParticipantIdOrderByLastActivityDesc(Long participantId);
    
    void deleteByExpiresAtBefore(java.time.LocalDateTime dateTime);
    
    List<ParticipantSession> findByExpiresAtBefore(java.time.LocalDateTime dateTime);
}

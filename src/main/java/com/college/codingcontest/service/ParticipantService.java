package com.college.codingcontest.service;

import com.college.codingcontest.dto.LanguageSelectionRequest;
import com.college.codingcontest.dto.ParticipantLoginRequest;
import com.college.codingcontest.dto.ParticipantLoginResponse;
import com.college.codingcontest.entity.Participant;
import com.college.codingcontest.entity.ParticipantSession;
import com.college.codingcontest.repository.ParticipantRepository;
import com.college.codingcontest.repository.ParticipantSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ParticipantService {
    
    @Autowired
    private ParticipantRepository participantRepository;
    
    @Autowired
    private ParticipantSessionRepository sessionRepository;
    
    @Autowired
    private com.college.codingcontest.security.CustomUserDetailsService customUserDetailsService;
    
    public ParticipantLoginResponse login(ParticipantLoginRequest request) {
        Participant participant = participantRepository.findByParticipantId(request.getParticipantId())
                .orElseThrow(() -> new RuntimeException("Invalid Participant ID"));
        
        if (!participant.getEnabled()) {
            throw new RuntimeException("Participant account is disabled");
        }
        
        participant.setOnlineStatus(true);
        participantRepository.save(participant);
        
        String sessionToken = UUID.randomUUID().toString();
        ParticipantSession session = new ParticipantSession();
        session.setParticipant(participant);
        session.setSessionToken(sessionToken);
        session.setExpiresAt(LocalDateTime.now().plusHours(2));
        sessionRepository.save(session);
        
        // Set Spring Security authentication
        UserDetails userDetails = customUserDetailsService.loadUserByUsername(participant.getParticipantId());
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userDetails, 
                null, 
                userDetails.getAuthorities()
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        return new ParticipantLoginResponse(
                sessionToken,
                participant.getParticipantId(),
                participant.getStudentName(),
                participant.getLanguageSelected(),
                participant.getCurrentStatus().name(),
                participant.getCurrentScore()
        );
    }
    
    public Participant selectLanguage(Long participantId, LanguageSelectionRequest request) {
        Participant participant = participantRepository.findById(participantId)
                .orElseThrow(() -> new RuntimeException("Participant not found"));
        
        if (participant.getLanguageSelected() != null) {
            throw new RuntimeException("Language already selected and cannot be changed");
        }
        
        participant.setLanguageSelected(request.getLanguage());
        participant.setCurrentStatus(Participant.ParticipantStatus.IN_PROGRESS);
        participant.setContestStartTime(LocalDateTime.now());
        
        return participantRepository.save(participant);
    }
    
    public Participant getParticipantById(Long id) {
        return participantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Participant not found"));
    }
    
    public Participant getParticipantByParticipantId(String participantId) {
        return participantRepository.findByParticipantId(participantId)
                .orElseThrow(() -> new RuntimeException("Participant not found"));
    }
    
    public List<Participant> getAllParticipants() {
        return participantRepository.findByEnabledTrue();
    }
    
    public List<Participant> getOnlineParticipants() {
        return participantRepository.findByOnlineStatusTrue();
    }
    
    public Participant createParticipant(Participant participant) {
        if (participantRepository.existsByParticipantId(participant.getParticipantId())) {
            throw new RuntimeException("Participant ID already exists");
        }
        return participantRepository.save(participant);
    }
    
    public Participant updateParticipant(Long id, Participant participant) {
        Participant existing = participantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Participant not found"));
        
        if (participant.getStudentName() != null) {
            existing.setStudentName(participant.getStudentName());
        }
        if (participant.getDepartment() != null) {
            existing.setDepartment(participant.getDepartment());
        }
        if (participant.getYear() != null) {
            existing.setYear(participant.getYear());
        }
        if (participant.getEmail() != null) {
            existing.setEmail(participant.getEmail());
        }
        if (participant.getEnabled() != null) {
            existing.setEnabled(participant.getEnabled());
        }
        
        return participantRepository.save(existing);
    }
    
    public void deleteParticipant(Long id) {
        participantRepository.deleteById(id);
    }
    
    public void updateScore(Long participantId, Integer score) {
        Participant participant = participantRepository.findById(participantId)
                .orElseThrow(() -> new RuntimeException("Participant not found"));
        participant.setCurrentScore(score);
        participantRepository.save(participant);
    }
    
    public void setOnlineStatus(Long participantId, boolean online) {
        Participant participant = participantRepository.findById(participantId)
                .orElseThrow(() -> new RuntimeException("Participant not found"));
        participant.setOnlineStatus(online);
        participantRepository.save(participant);
    }
    
    public void logout(String sessionToken) {
        Optional<ParticipantSession> session = sessionRepository.findBySessionToken(sessionToken);
        if (session.isPresent()) {
            Participant participant = session.get().getParticipant();
            participant.setOnlineStatus(false);
            participantRepository.save(participant);
            sessionRepository.delete(session.get());
        }
    }
    
    public Participant validateSession(String sessionToken) {
        ParticipantSession session = sessionRepository.findBySessionToken(sessionToken)
                .orElseThrow(() -> new RuntimeException("Invalid session token"));
        
        if (session.isExpired()) {
            sessionRepository.delete(session);
            throw new RuntimeException("Session expired");
        }
        
        session.setLastActivity(LocalDateTime.now());
        sessionRepository.save(session);
        
        return session.getParticipant();
    }
    
    public long getTotalParticipants() {
        return participantRepository.countByEnabledTrue();
    }
    
    public long getOnlineParticipantsCount() {
        return participantRepository.countByOnlineStatusTrue();
    }
}

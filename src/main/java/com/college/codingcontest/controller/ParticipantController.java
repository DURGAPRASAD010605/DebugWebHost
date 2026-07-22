package com.college.codingcontest.controller;

import com.college.codingcontest.dto.LanguageSelectionRequest;
import com.college.codingcontest.dto.ParticipantLoginRequest;
import com.college.codingcontest.dto.ParticipantLoginResponse;
import com.college.codingcontest.entity.Participant;
import com.college.codingcontest.service.ParticipantService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/participant")
@CrossOrigin(origins = "*")
public class ParticipantController {
    
    @Autowired
    private ParticipantService participantService;
    
    @PostMapping("/login")
    public ResponseEntity<ParticipantLoginResponse> login(@Valid @RequestBody ParticipantLoginRequest request) {
        ParticipantLoginResponse response = participantService.login(request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/select-language")
    public ResponseEntity<Participant> selectLanguage(
            @RequestHeader("X-Session-Token") String sessionToken,
            @Valid @RequestBody LanguageSelectionRequest request) {
        Participant participant = participantService.validateSession(sessionToken);
        Participant updated = participantService.selectLanguage(participant.getId(), request);
        return ResponseEntity.ok(updated);
    }
    
    @GetMapping("/profile")
    public ResponseEntity<Participant> getProfile(@RequestHeader("X-Session-Token") String sessionToken) {
        Participant participant = participantService.validateSession(sessionToken);
        return ResponseEntity.ok(participant);
    }
    
    @GetMapping("/all")
    public ResponseEntity<List<Participant>> getAllParticipants() {
        List<Participant> participants = participantService.getAllParticipants();
        return ResponseEntity.ok(participants);
    }
    
    @GetMapping("/online")
    public ResponseEntity<List<Participant>> getOnlineParticipants() {
        List<Participant> participants = participantService.getOnlineParticipants();
        return ResponseEntity.ok(participants);
    }
    
    @PostMapping("/create")
    public ResponseEntity<Participant> createParticipant(@RequestBody Participant participant) {
        Participant created = participantService.createParticipant(participant);
        return ResponseEntity.ok(created);
    }
    
    @PutMapping("/update/{id}")
    public ResponseEntity<Participant> updateParticipant(@PathVariable Long id, @RequestBody Participant participant) {
        Participant updated = participantService.updateParticipant(id, participant);
        return ResponseEntity.ok(updated);
    }
    
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteParticipant(@PathVariable Long id) {
        participantService.deleteParticipant(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader("X-Session-Token") String sessionToken) {
        participantService.logout(sessionToken);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/stats/total")
    public ResponseEntity<Long> getTotalParticipants() {
        return ResponseEntity.ok(participantService.getTotalParticipants());
    }
    
    @GetMapping("/stats/online")
    public ResponseEntity<Long> getOnlineParticipantsCount() {
        return ResponseEntity.ok(participantService.getOnlineParticipantsCount());
    }
}

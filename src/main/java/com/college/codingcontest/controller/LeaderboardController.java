package com.college.codingcontest.controller;

import com.college.codingcontest.entity.Leaderboard;
import com.college.codingcontest.service.LeaderboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
@CrossOrigin(origins = "*")
public class LeaderboardController {
    
    @Autowired
    private LeaderboardService leaderboardService;
    
    @GetMapping
    public ResponseEntity<List<Leaderboard>> getLeaderboard() {
        List<Leaderboard> leaderboard = leaderboardService.getLeaderboard();
        return ResponseEntity.ok(leaderboard);
    }
    
    @GetMapping("/top10")
    public ResponseEntity<List<Leaderboard>> getTop10() {
        List<Leaderboard> leaderboard = leaderboardService.getTop10();
        return ResponseEntity.ok(leaderboard);
    }
    
    @GetMapping("/participant/{participantId}")
    public ResponseEntity<Leaderboard> getParticipantEntry(@PathVariable Long participantId) {
        Leaderboard entry = leaderboardService.getParticipantLeaderboardEntry(participantId);
        return ResponseEntity.ok(entry);
    }
    
    @PostMapping("/update")
    public ResponseEntity<Void> updateLeaderboard() {
        leaderboardService.updateLeaderboard();
        return ResponseEntity.ok().build();
    }
}

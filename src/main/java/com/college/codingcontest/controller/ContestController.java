package com.college.codingcontest.controller;

import com.college.codingcontest.entity.Contest;
import com.college.codingcontest.entity.ContestLog;
import com.college.codingcontest.service.ContestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/contest")
@CrossOrigin(origins = "*")
public class ContestController {
    
    @Autowired
    private ContestService contestService;
    
    @GetMapping("/active")
    public ResponseEntity<Contest> getActiveContest() {
        Contest contest = contestService.getActiveContest();
        return ResponseEntity.ok(contest);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Contest> getContestById(@PathVariable Long id) {
        Contest contest = contestService.getContestById(id);
        return ResponseEntity.ok(contest);
    }
    
    @PostMapping("/create")
    public ResponseEntity<Contest> createContest(@RequestBody Contest contest) {
        Contest created = contestService.createContest(contest);
        return ResponseEntity.ok(created);
    }
    
    @PutMapping("/update/{id}")
    public ResponseEntity<Contest> updateContest(@PathVariable Long id, @RequestBody Contest contest) {
        Contest updated = contestService.updateContest(id, contest);
        return ResponseEntity.ok(updated);
    }
    
    @PostMapping("/{id}/start")
    public ResponseEntity<Contest> startContest(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String adminId = request.get("adminId");
        Contest contest = contestService.startContest(id, adminId);
        return ResponseEntity.ok(contest);
    }
    
    @PostMapping("/{id}/pause")
    public ResponseEntity<Contest> pauseContest(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String adminId = request.get("adminId");
        Contest contest = contestService.pauseContest(id, adminId);
        return ResponseEntity.ok(contest);
    }
    
    @PostMapping("/{id}/resume")
    public ResponseEntity<Contest> resumeContest(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String adminId = request.get("adminId");
        Contest contest = contestService.resumeContest(id, adminId);
        return ResponseEntity.ok(contest);
    }
    
    @PostMapping("/{id}/end")
    public ResponseEntity<Contest> endContest(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String adminId = request.get("adminId");
        Contest contest = contestService.endContest(id, adminId);
        return ResponseEntity.ok(contest);
    }
    
    @PostMapping("/{id}/extend")
    public ResponseEntity<Contest> extendTime(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        String adminId = (String) request.get("adminId");
        int additionalMinutes = (Integer) request.get("additionalMinutes");
        Contest contest = contestService.extendTime(id, additionalMinutes, adminId);
        return ResponseEntity.ok(contest);
    }
    
    @PostMapping("/{id}/toggle-leaderboard")
    public ResponseEntity<Contest> toggleLeaderboardFreeze(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String adminId = request.get("adminId");
        Contest contest = contestService.toggleLeaderboardFreeze(id, adminId);
        return ResponseEntity.ok(contest);
    }
    
    @PostMapping("/{id}/banner")
    public ResponseEntity<Contest> updateAnnouncementBanner(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String adminId = request.get("adminId");
        String banner = request.get("banner");
        Contest contest = contestService.updateAnnouncementBanner(id, banner, adminId);
        return ResponseEntity.ok(contest);
    }
    
    @GetMapping("/{id}/logs")
    public ResponseEntity<List<ContestLog>> getContestLogs(@PathVariable Long id) {
        List<ContestLog> logs = contestService.getContestLogs(id);
        return ResponseEntity.ok(logs);
    }
    
    @GetMapping("/{id}/remaining-time")
    public ResponseEntity<Long> getRemainingTime(@PathVariable Long id) {
        long remainingSeconds = contestService.getRemainingTime(id);
        return ResponseEntity.ok(remainingSeconds);
    }
}

package com.college.codingcontest.controller;

import com.college.codingcontest.entity.Announcement;
import com.college.codingcontest.entity.Contest;
import com.college.codingcontest.entity.Leaderboard;
import com.college.codingcontest.service.AnnouncementService;
import com.college.codingcontest.service.ContestService;
import com.college.codingcontest.service.LeaderboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Controller;
import java.util.List;
import java.util.Map;

@Controller
public class WebSocketController {
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    @Autowired
    private LeaderboardService leaderboardService;
    
    @Autowired
    private ContestService contestService;
    
    @Autowired
    private AnnouncementService announcementService;
    
    // Broadcast leaderboard updates
    @MessageMapping("/leaderboard/update")
    @SendTo("/topic/leaderboard")
    public List<Leaderboard> updateLeaderboard() {
        leaderboardService.updateLeaderboard();
        return leaderboardService.getLeaderboard();
    }
    
    // Broadcast timer updates
    @MessageMapping("/timer/update")
    @SendTo("/topic/timer")
    public Map<String, Object> updateTimer() {
        Contest contest = contestService.getActiveContest();
        long remainingTime = contestService.getRemainingTime(contest.getId());
        
        return Map.of(
                "contestId", contest.getId(),
                "remainingTime", remainingTime,
                "status", contest.getStatus().name(),
                "leaderboardFrozen", contest.getLeaderboardFrozen()
        );
    }
    
    // Broadcast announcements
    @MessageMapping("/announcement/broadcast")
    @SendTo("/topic/announcements")
    public Announcement broadcastAnnouncement(Map<String, Object> payload) {
        Long contestId = Long.valueOf(payload.get("contestId").toString());
        String title = (String) payload.get("title");
        String message = (String) payload.get("message");
        String createdBy = (String) payload.get("createdBy");
        
        Announcement announcement = new Announcement();
        announcement.setTitle(title);
        announcement.setMessage(message);
        
        return announcementService.createAnnouncement(contestId, announcement, createdBy);
    }
    
    // Scheduled leaderboard update every 5 seconds
    @Scheduled(fixedRate = 5000)
    public void scheduledLeaderboardUpdate() {
        try {
            Contest contest = contestService.getActiveContest();
            if (contest.getStatus() == Contest.ContestStatus.RUNNING && !contest.getLeaderboardFrozen()) {
                leaderboardService.updateLeaderboard();
                List<Leaderboard> leaderboard = leaderboardService.getLeaderboard();
                messagingTemplate.convertAndSend("/topic/leaderboard", leaderboard);
            }
        } catch (Exception e) {
            // Log error but don't stop scheduled task
        }
    }
    
    // Scheduled timer update every second
    @Scheduled(fixedRate = 1000)
    public void scheduledTimerUpdate() {
        try {
            Contest contest = contestService.getActiveContest();
            if (contest.getStatus() == Contest.ContestStatus.RUNNING) {
                long remainingTime = contestService.getRemainingTime(contest.getId());
                
                Map<String, Object> timerData = Map.of(
                        "contestId", contest.getId(),
                        "remainingTime", remainingTime,
                        "status", contest.getStatus().name(),
                        "leaderboardFrozen", contest.getLeaderboardFrozen()
                );
                
                messagingTemplate.convertAndSend("/topic/timer", timerData);
                
                // Auto-submit if time is up
                if (remainingTime <= 0) {
                    contestService.endContest(contest.getId(), "SYSTEM");
                }
            }
        } catch (Exception e) {
            // Log error but don't stop scheduled task
        }
    }
    
    // Method to manually trigger leaderboard update
    public void broadcastLeaderboard() {
        leaderboardService.updateLeaderboard();
        List<Leaderboard> leaderboard = leaderboardService.getLeaderboard();
        messagingTemplate.convertAndSend("/topic/leaderboard", leaderboard);
    }
    
    // Method to manually broadcast announcement
    public void broadcastAnnouncement(Announcement announcement) {
        messagingTemplate.convertAndSend("/topic/announcements", announcement);
    }
    
    // Method to broadcast contest status change
    public void broadcastContestStatus(Contest contest) {
        Map<String, Object> contestData = Map.of(
                "contestId", contest.getId(),
                "status", contest.getStatus().name(),
                "startTime", contest.getStartTime().toString(),
                "endTime", contest.getEndTime().toString(),
                "durationMinutes", contest.getDurationMinutes()
        );
        messagingTemplate.convertAndSend("/topic/contest", contestData);
    }
}

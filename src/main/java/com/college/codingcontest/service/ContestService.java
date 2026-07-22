package com.college.codingcontest.service;

import com.college.codingcontest.entity.Contest;
import com.college.codingcontest.entity.ContestLog;
import com.college.codingcontest.repository.ContestRepository;
import com.college.codingcontest.repository.ContestLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ContestService {
    
    @Autowired
    private ContestRepository contestRepository;
    
    @Autowired
    private ContestLogRepository contestLogRepository;
    
    public Contest getActiveContest() {
        return contestRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new RuntimeException("No contest found"));
    }
    
    public Contest getContestById(Long id) {
        return contestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contest not found"));
    }
    
    public Contest createContest(Contest contest) {
        return contestRepository.save(contest);
    }
    
    public Contest updateContest(Long id, Contest contest) {
        Contest existing = contestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contest not found"));
        
        if (contest.getName() != null) {
            existing.setName(contest.getName());
        }
        if (contest.getDescription() != null) {
            existing.setDescription(contest.getDescription());
        }
        if (contest.getStartTime() != null) {
            existing.setStartTime(contest.getStartTime());
        }
        if (contest.getEndTime() != null) {
            existing.setEndTime(contest.getEndTime());
        }
        if (contest.getDurationMinutes() != null) {
            existing.setDurationMinutes(contest.getDurationMinutes());
        }
        if (contest.getStatus() != null) {
            existing.setStatus(contest.getStatus());
        }
        
        return contestRepository.save(existing);
    }
    
    public Contest startContest(Long id, String adminId) {
        Contest contest = contestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contest not found"));
        
        contest.setStatus(Contest.ContestStatus.RUNNING);
        contest.setStartTime(LocalDateTime.now());
        contest.setEndTime(LocalDateTime.now().plusMinutes(contest.getDurationMinutes()));
        
        Contest saved = contestRepository.save(contest);
        
        logAction(id, "START_CONTEST", adminId, "Contest started");
        
        return saved;
    }
    
    public Contest pauseContest(Long id, String adminId) {
        Contest contest = contestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contest not found"));
        
        if (contest.getStatus() != Contest.ContestStatus.RUNNING) {
            throw new RuntimeException("Contest is not running");
        }
        
        contest.setStatus(Contest.ContestStatus.PAUSED);
        Contest saved = contestRepository.save(contest);
        
        logAction(id, "PAUSE_CONTEST", adminId, "Contest paused");
        
        return saved;
    }
    
    public Contest resumeContest(Long id, String adminId) {
        Contest contest = contestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contest not found"));
        
        if (contest.getStatus() != Contest.ContestStatus.PAUSED) {
            throw new RuntimeException("Contest is not paused");
        }
        
        contest.setStatus(Contest.ContestStatus.RUNNING);
        long pausedDuration = java.time.Duration.between(contest.getEndTime(), LocalDateTime.now()).toMinutes();
        contest.setEndTime(contest.getEndTime().plusMinutes(pausedDuration));
        
        Contest saved = contestRepository.save(contest);
        
        logAction(id, "RESUME_CONTEST", adminId, "Contest resumed");
        
        return saved;
    }
    
    public Contest endContest(Long id, String adminId) {
        Contest contest = contestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contest not found"));
        
        contest.setStatus(Contest.ContestStatus.ENDED);
        contest.setEndTime(LocalDateTime.now());
        
        Contest saved = contestRepository.save(contest);
        
        logAction(id, "END_CONTEST", adminId, "Contest ended");
        
        return saved;
    }
    
    public Contest extendTime(Long id, int additionalMinutes, String adminId) {
        Contest contest = contestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contest not found"));
        
        contest.setEndTime(contest.getEndTime().plusMinutes(additionalMinutes));
        contest.setDurationMinutes(contest.getDurationMinutes() + additionalMinutes);
        
        Contest saved = contestRepository.save(contest);
        
        logAction(id, "EXTEND_TIME", adminId, "Contest extended by " + additionalMinutes + " minutes");
        
        return saved;
    }
    
    public Contest toggleLeaderboardFreeze(Long id, String adminId) {
        Contest contest = contestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contest not found"));
        
        contest.setLeaderboardFrozen(!contest.getLeaderboardFrozen());
        
        Contest saved = contestRepository.save(contest);
        
        String action = contest.getLeaderboardFrozen() ? "FREEZE_LEADERBOARD" : "UNFREEZE_LEADERBOARD";
        logAction(id, action, adminId, "Leaderboard " + (contest.getLeaderboardFrozen() ? "frozen" : "unfrozen"));
        
        return saved;
    }
    
    public Contest updateAnnouncementBanner(Long id, String banner, String adminId) {
        Contest contest = contestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contest not found"));
        
        contest.setAnnouncementBanner(banner);
        
        Contest saved = contestRepository.save(contest);
        
        logAction(id, "UPDATE_BANNER", adminId, "Announcement banner updated");
        
        return saved;
    }
    
    public List<ContestLog> getContestLogs(Long contestId) {
        return contestLogRepository.findByContestIdOrderByTimestampDesc(contestId);
    }
    
    private void logAction(Long contestId, String action, String performedBy, String details) {
        ContestLog log = new ContestLog();
        log.setContest(getContestById(contestId));
        log.setAction(action);
        log.setPerformedBy(performedBy);
        log.setDetails(details);
        contestLogRepository.save(log);
    }
    
    public long getRemainingTime(Long contestId) {
        Contest contest = getContestById(contestId);
        if (contest.getStatus() != Contest.ContestStatus.RUNNING) {
            return 0;
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(contest.getEndTime())) {
            return 0;
        }
        return java.time.Duration.between(now, contest.getEndTime()).getSeconds();
    }
}

package com.college.codingcontest.service;

import com.college.codingcontest.entity.Contest;
import com.college.codingcontest.entity.Leaderboard;
import com.college.codingcontest.entity.Participant;
import com.college.codingcontest.entity.Score;
import com.college.codingcontest.repository.ContestRepository;
import com.college.codingcontest.repository.LeaderboardRepository;
import com.college.codingcontest.repository.ParticipantRepository;
import com.college.codingcontest.repository.ScoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LeaderboardService {
    
    @Autowired
    private LeaderboardRepository leaderboardRepository;
    
    @Autowired
    private ParticipantRepository participantRepository;
    
    @Autowired
    private ScoreRepository scoreRepository;
    
    @Autowired
    private ContestRepository contestRepository;
    
    @Transactional
    public void updateLeaderboard() {
        Contest contest = contestRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new RuntimeException("No contest found"));
        
        if (contest.getLeaderboardFrozen()) {
            return;
        }
        
        List<Participant> participants = participantRepository.findByEnabledTrue();
        
        List<LeaderboardEntry> entries = new ArrayList<>();
        
        for (Participant participant : participants) {
            List<Score> scores = scoreRepository.findByParticipantId(participant.getId());
            
            int totalScore = scores.stream().mapToInt(Score::getBestScore).sum();
            long solvedCount = scores.stream().filter(Score::getSolved).count();
            
            // Calculate penalty (20 * (attempts - 1) for each solved question)
            int penalty = scores.stream()
                    .filter(Score::getSolved)
                    .mapToInt(s -> 20 * (s.getAttempts() - 1))
                    .sum();
            
            // Get last submission time
            java.time.LocalDateTime lastSubmission = scores.stream()
                    .map(Score::getLastSubmissionTime)
                    .filter(java.util.Objects::nonNull)
                    .max(java.time.LocalDateTime::compareTo)
                    .orElse(null);
            
            LeaderboardEntry entry = new LeaderboardEntry();
            entry.setParticipantId(participant.getId());
            entry.setParticipantIdStr(participant.getParticipantId());
            entry.setStudentName(participant.getStudentName());
            entry.setTotalScore(totalScore);
            entry.setSolvedQuestions((int) solvedCount);
            entry.setPenalty(penalty);
            entry.setLastSubmissionTime(lastSubmission);
            entry.setLanguage(participant.getLanguageSelected());
            
            entries.add(entry);
        }
        
        // Sort by score (desc), solved (desc), penalty (asc), time (asc)
        entries.sort(Comparator
                .comparingInt(LeaderboardEntry::getTotalScore).reversed()
                .thenComparingInt(LeaderboardEntry::getSolvedQuestions).reversed()
                .thenComparingInt(LeaderboardEntry::getPenalty)
                .thenComparing(LeaderboardEntry::getLastSubmissionTime, Comparator.nullsLast(java.time.LocalDateTime::compareTo))
        );
        
        // Assign ranks and save
        leaderboardRepository.deleteAll();
        
        int ranking = 1;
        for (LeaderboardEntry entry : entries) {
            Leaderboard leaderboard = new Leaderboard();
            leaderboard.setParticipant(participantRepository.findById(entry.getParticipantId()).orElseThrow());
            leaderboard.setRanking(ranking);
            leaderboard.setTotalScore(entry.getTotalScore());
            leaderboard.setSolvedQuestions(entry.getSolvedQuestions());
            leaderboard.setPenalty(entry.getPenalty());
            leaderboard.setLastSubmissionTime(entry.getLastSubmissionTime());
            leaderboard.setLanguage(entry.getLanguage());
            
            leaderboardRepository.save(leaderboard);
            ranking++;
        }
    }
    
    public List<Leaderboard> getLeaderboard() {
        return leaderboardRepository.findAllByOrderByRankingAsc();
    }
    
    public List<Leaderboard> getTop10() {
        return leaderboardRepository.findTop10ByOrderByTotalScoreDescSolvedQuestionsDescLastSubmissionTimeAsc();
    }
    
    public Leaderboard getParticipantLeaderboardEntry(Long participantId) {
        return leaderboardRepository.findByParticipantId(participantId).orElse(null);
    }
    
    private static class LeaderboardEntry {
        private Long participantId;
        private String participantIdStr;
        private String studentName;
        private int totalScore;
        private int solvedQuestions;
        private int penalty;
        private java.time.LocalDateTime lastSubmissionTime;
        private String language;
        
        // Getters and setters
        public Long getParticipantId() { return participantId; }
        public void setParticipantId(Long participantId) { this.participantId = participantId; }
        public String getParticipantIdStr() { return participantIdStr; }
        public void setParticipantIdStr(String participantIdStr) { this.participantIdStr = participantIdStr; }
        public String getStudentName() { return studentName; }
        public void setStudentName(String studentName) { this.studentName = studentName; }
        public int getTotalScore() { return totalScore; }
        public void setTotalScore(int totalScore) { this.totalScore = totalScore; }
        public int getSolvedQuestions() { return solvedQuestions; }
        public void setSolvedQuestions(int solvedQuestions) { this.solvedQuestions = solvedQuestions; }
        public int getPenalty() { return penalty; }
        public void setPenalty(int penalty) { this.penalty = penalty; }
        public java.time.LocalDateTime getLastSubmissionTime() { return lastSubmissionTime; }
        public void setLastSubmissionTime(java.time.LocalDateTime lastSubmissionTime) { this.lastSubmissionTime = lastSubmissionTime; }
        public String getLanguage() { return language; }
        public void setLanguage(String language) { this.language = language; }
    }
}

package com.college.codingcontest.repository;

import com.college.codingcontest.entity.Leaderboard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface LeaderboardRepository extends JpaRepository<Leaderboard, Long> {
    
    Optional<Leaderboard> findByParticipantId(Long participantId);
    
    List<Leaderboard> findAllByOrderByRankingAsc();
    
    List<Leaderboard> findAllByOrderByTotalScoreDescSolvedQuestionsDescLastSubmissionTimeAsc();
    
    List<Leaderboard> findTop10ByOrderByTotalScoreDescSolvedQuestionsDescLastSubmissionTimeAsc();
    
    long count();
}

package com.college.codingcontest.repository;

import com.college.codingcontest.entity.ContestLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ContestLogRepository extends JpaRepository<ContestLog, Long> {
    
    List<ContestLog> findByContestIdOrderByTimestampDesc(Long contestId);
    
    List<ContestLog> findByPerformedByOrderByTimestampDesc(String performedBy);
    
    List<ContestLog> findTop50ByContestIdOrderByTimestampDesc(Long contestId);
}

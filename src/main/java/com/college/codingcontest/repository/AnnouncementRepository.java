package com.college.codingcontest.repository;

import com.college.codingcontest.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    
    List<Announcement> findByContestIdOrderByCreatedAtDesc(Long contestId);
    
    List<Announcement> findByContestIdAndPriorityOrderByCreatedAtDesc(Long contestId, Announcement.Priority priority);
    
    List<Announcement> findTop5ByContestIdOrderByCreatedAtDesc(Long contestId);
}

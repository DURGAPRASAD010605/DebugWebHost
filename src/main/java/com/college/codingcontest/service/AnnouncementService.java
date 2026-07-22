package com.college.codingcontest.service;

import com.college.codingcontest.entity.Announcement;
import com.college.codingcontest.entity.Contest;
import com.college.codingcontest.repository.AnnouncementRepository;
import com.college.codingcontest.repository.ContestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AnnouncementService {
    
    @Autowired
    private AnnouncementRepository announcementRepository;
    
    @Autowired
    private ContestRepository contestRepository;
    
    public List<Announcement> getAnnouncementsByContest(Long contestId) {
        return announcementRepository.findByContestIdOrderByCreatedAtDesc(contestId);
    }
    
    public List<Announcement> getRecentAnnouncements(Long contestId) {
        return announcementRepository.findTop5ByContestIdOrderByCreatedAtDesc(contestId);
    }
    
    public Announcement createAnnouncement(Long contestId, Announcement announcement, String createdBy) {
        Contest contest = contestRepository.findById(contestId)
                .orElseThrow(() -> new RuntimeException("Contest not found"));
        
        announcement.setContest(contest);
        announcement.setCreatedBy(createdBy);
        
        return announcementRepository.save(announcement);
    }
    
    public Announcement updateAnnouncement(Long id, Announcement announcement) {
        Announcement existing = announcementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Announcement not found"));
        
        if (announcement.getTitle() != null) {
            existing.setTitle(announcement.getTitle());
        }
        if (announcement.getMessage() != null) {
            existing.setMessage(announcement.getMessage());
        }
        if (announcement.getPriority() != null) {
            existing.setPriority(announcement.getPriority());
        }
        
        return announcementRepository.save(existing);
    }
    
    public void deleteAnnouncement(Long id) {
        announcementRepository.deleteById(id);
    }
}

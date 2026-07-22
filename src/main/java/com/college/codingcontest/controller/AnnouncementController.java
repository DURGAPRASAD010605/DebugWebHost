package com.college.codingcontest.controller;

import com.college.codingcontest.entity.Announcement;
import com.college.codingcontest.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/announcements")
@CrossOrigin(origins = "*")
public class AnnouncementController {
    
    @Autowired
    private AnnouncementService announcementService;
    
    @GetMapping("/contest/{contestId}")
    public ResponseEntity<List<Announcement>> getAnnouncements(@PathVariable Long contestId) {
        List<Announcement> announcements = announcementService.getAnnouncementsByContest(contestId);
        return ResponseEntity.ok(announcements);
    }
    
    @GetMapping("/contest/{contestId}/recent")
    public ResponseEntity<List<Announcement>> getRecentAnnouncements(@PathVariable Long contestId) {
        List<Announcement> announcements = announcementService.getRecentAnnouncements(contestId);
        return ResponseEntity.ok(announcements);
    }
    
    @PostMapping("/create")
    public ResponseEntity<Announcement> createAnnouncement(@RequestBody Map<String, Object> request) {
        Long contestId = Long.valueOf(request.get("contestId").toString());
        String createdBy = request.get("createdBy").toString();
        
        Announcement announcement = new Announcement();
        announcement.setTitle((String) request.get("title"));
        announcement.setMessage((String) request.get("message"));
        if (request.get("priority") != null) {
            announcement.setPriority(Announcement.Priority.valueOf(request.get("priority").toString()));
        }
        
        Announcement created = announcementService.createAnnouncement(contestId, announcement, createdBy);
        return ResponseEntity.ok(created);
    }
    
    @PutMapping("/update/{id}")
    public ResponseEntity<Announcement> updateAnnouncement(@PathVariable Long id, @RequestBody Announcement announcement) {
        Announcement updated = announcementService.updateAnnouncement(id, announcement);
        return ResponseEntity.ok(updated);
    }
    
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteAnnouncement(@PathVariable Long id) {
        announcementService.deleteAnnouncement(id);
        return ResponseEntity.ok().build();
    }
}

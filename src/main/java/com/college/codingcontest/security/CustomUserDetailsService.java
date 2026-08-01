package com.college.codingcontest.security;

import com.college.codingcontest.entity.Admin;
import com.college.codingcontest.entity.Participant;
import com.college.codingcontest.repository.AdminRepository;
import com.college.codingcontest.repository.ParticipantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.ArrayList;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    
    @Autowired
    private AdminRepository adminRepository;
    
    @Autowired
    private ParticipantRepository participantRepository;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Try admin first
        Admin admin = adminRepository.findByAdminId(username).orElse(null);
        if (admin != null) {
            return User.builder()
                    .username(admin.getAdminId())
                    .password(admin.getPassword())
                    .authorities(new ArrayList<>())
                    .build();
        }
        
        // Try participant
        Participant participant = participantRepository.findByParticipantId(username).orElse(null);
        if (participant != null) {
            return User.builder()
                    .username(participant.getParticipantId())
                    .password("") // Participants don't have passwords in this system
                    .authorities(new ArrayList<>())
                    .build();
        }
        
        throw new UsernameNotFoundException("User not found with ID: " + username);
    }
}

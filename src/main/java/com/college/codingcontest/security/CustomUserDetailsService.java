package com.college.codingcontest.security;

import com.college.codingcontest.entity.Admin;
import com.college.codingcontest.repository.AdminRepository;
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
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Admin admin = adminRepository.findByAdminId(username)
                .orElseThrow(() -> new UsernameNotFoundException("Admin not found with ID: " + username));
        
        return User.builder()
                .username(admin.getAdminId())
                .password(admin.getPassword())
                .authorities(new ArrayList<>())
                .build();
    }
}

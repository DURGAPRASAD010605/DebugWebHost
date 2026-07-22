package com.college.codingcontest.service;

import com.college.codingcontest.dto.AdminLoginRequest;
import com.college.codingcontest.dto.AdminLoginResponse;
import com.college.codingcontest.entity.Admin;
import com.college.codingcontest.repository.AdminRepository;
import com.college.codingcontest.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class AdminService {
    
    @Autowired
    private AdminRepository adminRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    public AdminLoginResponse login(AdminLoginRequest request) {
        Admin admin = adminRepository.findByAdminId(request.getAdminId())
                .orElseThrow(() -> new RuntimeException("Invalid admin ID or password"));
        
        if (!passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
            throw new RuntimeException("Invalid admin ID or password");
        }
        
        admin.setLastLogin(LocalDateTime.now());
        adminRepository.save(admin);
        
        String token = jwtUtil.generateToken(admin.getAdminId());
        
        return new AdminLoginResponse(token, admin.getAdminId(), admin.getName(), admin.getEmail());
    }
    
    public Optional<Admin> findByAdminId(String adminId) {
        return adminRepository.findByAdminId(adminId);
    }
    
    public Admin createAdmin(Admin admin) {
        if (adminRepository.existsByAdminId(admin.getAdminId())) {
            throw new RuntimeException("Admin ID already exists");
        }
        if (adminRepository.existsByEmail(admin.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        return adminRepository.save(admin);
    }
    
    public Admin updateAdmin(String adminId, Admin admin) {
        Admin existingAdmin = adminRepository.findByAdminId(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found"));
        
        if (admin.getName() != null) {
            existingAdmin.setName(admin.getName());
        }
        if (admin.getEmail() != null && !admin.getEmail().equals(existingAdmin.getEmail())) {
            if (adminRepository.existsByEmail(admin.getEmail())) {
                throw new RuntimeException("Email already exists");
            }
            existingAdmin.setEmail(admin.getEmail());
        }
        if (admin.getPassword() != null && !admin.getPassword().isEmpty()) {
            existingAdmin.setPassword(passwordEncoder.encode(admin.getPassword()));
        }
        
        return adminRepository.save(existingAdmin);
    }
}

package com.college.codingcontest.controller;

import com.college.codingcontest.dto.AdminLoginRequest;
import com.college.codingcontest.dto.AdminLoginResponse;
import com.college.codingcontest.entity.Admin;
import com.college.codingcontest.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {
    
    @Autowired
    private AdminService adminService;
    
    @PostMapping("/login")
    public ResponseEntity<AdminLoginResponse> login(@Valid @RequestBody AdminLoginRequest request) {
        AdminLoginResponse response = adminService.login(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/profile")
    public ResponseEntity<Admin> getProfile(@RequestHeader("Authorization") String token) {
        // Extract admin ID from token and return profile
        // This would require token validation
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/create")
    public ResponseEntity<Admin> createAdmin(@RequestBody Admin admin) {
        Admin created = adminService.createAdmin(admin);
        return ResponseEntity.ok(created);
    }
    
    @PutMapping("/update/{adminId}")
    public ResponseEntity<Admin> updateAdmin(@PathVariable String adminId, @RequestBody Admin admin) {
        Admin updated = adminService.updateAdmin(adminId, admin);
        return ResponseEntity.ok(updated);
    }
}

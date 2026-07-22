package com.college.codingcontest.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminLoginRequest {
    
    @NotBlank(message = "Admin ID is required")
    private String adminId;
    
    @NotBlank(message = "Password is required")
    private String password;
}

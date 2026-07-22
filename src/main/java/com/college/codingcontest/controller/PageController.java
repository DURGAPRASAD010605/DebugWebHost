package com.college.codingcontest.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {
    
    @GetMapping("/")
    public String index() {
        return "index";
    }
    
    @GetMapping("/admin-login")
    public String adminLogin() {
        return "admin-login";
    }
    
    @GetMapping("/language-selection")
    public String languageSelection() {
        return "language-selection";
    }
    
    @GetMapping("/contest-workspace")
    public String contestWorkspace() {
        return "contest-workspace";
    }
    
    @GetMapping("/admin-dashboard")
    public String adminDashboard() {
        return "admin-dashboard";
    }
}

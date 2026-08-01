package com.college.codingcontest.security;

import com.college.codingcontest.entity.ParticipantSession;
import com.college.codingcontest.repository.ParticipantSessionRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
public class SessionTokenAuthenticationFilter extends OncePerRequestFilter {
    
    @Autowired
    private ParticipantSessionRepository sessionRepository;
    
    @Autowired
    private CustomUserDetailsService customUserDetailsService;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String sessionToken = request.getHeader("X-Session-Token");
        
        if (sessionToken != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                ParticipantSession session = sessionRepository.findBySessionToken(sessionToken).orElse(null);
                
                if (session != null && !session.isExpired()) {
                    // Update last activity
                    session.setLastActivity(LocalDateTime.now());
                    sessionRepository.save(session);
                    
                    // Load user details and set authentication
                    UserDetails userDetails = customUserDetailsService.loadUserByUsername(
                            session.getParticipant().getParticipantId()
                    );
                    
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (Exception e) {
                // Invalid session, just continue without authentication
            }
        }
        
        filterChain.doFilter(request, response);
    }
}

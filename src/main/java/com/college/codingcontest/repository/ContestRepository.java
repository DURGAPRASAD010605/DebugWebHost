package com.college.codingcontest.repository;

import com.college.codingcontest.entity.Contest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ContestRepository extends JpaRepository<Contest, Long> {
    
    Optional<Contest> findFirstByOrderByIdAsc();
    
    Optional<Contest> findByStatus(Contest.ContestStatus status);
}

package com.transparentprocure.repository;

import com.transparentprocure.entity.Audit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditRepository extends JpaRepository<Audit, String> {
    
    List<Audit> findByStatus(String status);
    
    List<Audit> findByType(String type);
    
    List<Audit> findByStartDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    List<Audit> findByAssignedToContaining(String assignee);
    
    @Query("SELECT a FROM Audit a WHERE a.status = 'in_progress'")
    List<Audit> findInProgressAudits();
    
    @Query("SELECT COUNT(a) FROM Audit a WHERE a.status = ?1")
    Long countByStatus(String status);
}

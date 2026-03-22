package com.transparentprocure.repository;

import com.transparentprocure.entity.FraudAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FraudAlertRepository extends JpaRepository<FraudAlert, String> {
    
    List<FraudAlert> findByStatus(String status);
    
    List<FraudAlert> findBySeverity(String severity);
    
    List<FraudAlert> findByDetectedBy(String detectedBy);
    
    List<FraudAlert> findByAssignedTo(String assignedTo);
    
    List<FraudAlert> findByDetectedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    List<FraudAlert> findByStatusIn(List<String> statuses);
    
    @Query("SELECT f FROM FraudAlert f WHERE f.severity = 'high' AND f.status IN ('open', 'investigating')")
    List<FraudAlert> findHighPriorityOpenAlerts();
    
    @Query("SELECT COUNT(f) FROM FraudAlert f WHERE f.status = ?1")
    Long countByStatus(String status);
}

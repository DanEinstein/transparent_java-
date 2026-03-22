package com.transparentprocure.repository;

import com.transparentprocure.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, String> {
    
    List<Report> findByCategory(String category);
    
    List<Report> findByType(String type);
    
    List<Report> findByStatus(String status);
    
    List<Report> findByPeriod(String period);
    
    List<Report> findByGeneratedBy(String generatedBy);
    
    List<Report> findByGeneratedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    List<Report> findByAccessLevel(String accessLevel);
    
    @Query("SELECT r FROM Report r WHERE r.status = 'published' ORDER BY r.generatedAt DESC")
    List<Report> findPublishedReportsOrderByDateDesc();
    
    @Query("SELECT COUNT(r) FROM Report r WHERE r.category = ?1 AND r.period = ?2")
    Long countByCategoryAndPeriod(String category, String period);
}

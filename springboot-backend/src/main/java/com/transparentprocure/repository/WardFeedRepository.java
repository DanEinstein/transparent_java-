package com.transparentprocure.repository;

import com.transparentprocure.entity.WardFeed;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface WardFeedRepository extends JpaRepository<WardFeed, String> {
    
    List<WardFeed> findByWard(String ward);
    
    List<WardFeed> findByEventType(String eventType);
    
    List<WardFeed> findByPriority(String priority);
    
    List<WardFeed> findByTimestampBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    List<WardFeed> findByWardOrderByTimestampDesc(String ward);
    
    @Query("SELECT w FROM WardFeed w WHERE w.priority IN ('high', 'critical') ORDER BY w.timestamp DESC")
    List<WardFeed> findHighPriorityFeed();
    
    @Query("SELECT COUNT(w) FROM WardFeed w WHERE w.ward = ?1 AND w.timestamp >= ?2")
    Long countByWardAndTimestampAfter(String ward, LocalDateTime timestamp);
}

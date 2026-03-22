package com.transparentprocure.repository;

import com.transparentprocure.entity.PriceAnomaly;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PriceAnomalyRepository extends JpaRepository<PriceAnomaly, String> {
    
    List<PriceAnomaly> findByStatus(String status);
    
    List<PriceAnomaly> findByItemCategory(String itemCategory);
    
    List<PriceAnomaly> findByContractor(String contractor);
    
    List<PriceAnomaly> findBySubmittedDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    List<PriceAnomaly> findByVarianceGreaterThan(Double variance);
    
    @Query("SELECT p FROM PriceAnomaly p WHERE p.status = 'flagged' ORDER BY p.variance DESC")
    List<PriceAnomaly> findFlaggedAnomaliesOrderByVarianceDesc();
    
    @Query("SELECT COUNT(p) FROM PriceAnomaly p WHERE p.status = ?1")
    Long countByStatus(String status);
    
    @Query("SELECT AVG(p.variance) FROM PriceAnomaly p WHERE p.itemCategory = ?1")
    Double averageVarianceByCategory(String category);
}

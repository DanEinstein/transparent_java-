package com.transparentprocure.repository;

import com.transparentprocure.entity.Tender;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TenderRepository extends JpaRepository<Tender, String> {
    
    Optional<Tender> findByTenderNumber(String tenderNumber);
    
    List<Tender> findByStatus(String status);
    
    List<Tender> findByCategory(String category);
    
    List<Tender> findByProcurementEntity(String procurementEntity);
    
    List<Tender> findByAwardedContractor(String awardedContractor);
    
    List<Tender> findByPublishedDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    List<Tender> findByClosingDateAfter(LocalDateTime date);
    
    @Query("SELECT t FROM Tender t WHERE t.awardValue IS NOT NULL ORDER BY t.awardValue DESC")
    List<Tender> findAwardedTendersOrderByValueDesc();
    
    @Query("SELECT t FROM Tender t WHERE t.status = 'OPEN' AND t.closingDate > ?1")
    List<Tender> findOpenTendersClosingAfter(LocalDateTime date);
}

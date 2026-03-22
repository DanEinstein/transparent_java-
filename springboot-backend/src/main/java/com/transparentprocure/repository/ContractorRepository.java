package com.transparentprocure.repository;

import com.transparentprocure.entity.Contractor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContractorRepository extends JpaRepository<Contractor, String> {
    
    Optional<Contractor> findByLicenseNumber(String licenseNumber);
    
    Optional<Contractor> findByKraPin(String kraPin);
    
    List<Contractor> findByCategory(String category);
    
    List<Contractor> findByRegion(String region);
    
    List<Contractor> findByStatus(String status);
    
    List<Contractor> findByBlacklistedTrue();
    
    @Query("SELECT c FROM Contractor c WHERE c.complianceScore < ?1")
    List<Contractor> findByComplianceScoreLessThan(Integer score);
    
    @Query("SELECT c FROM Contractor c WHERE c.rating >= ?1")
    List<Contractor> findByRatingGreaterThanEqual(Double rating);
}

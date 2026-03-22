package com.transparentprocure.repository;

import com.transparentprocure.entity.DashboardStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DashboardStatsRepository extends JpaRepository<DashboardStats, String> {
    
    DashboardStats findFirstByOrderByUpdatedAtDesc();
}

package com.transparentprocure.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "dashboard_stats")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStats {
    
    @Id
    private String id;
    
    @Column(name = "avg_bid_deviation")
    private BigDecimal avgBidDeviation;
    
    @Column(name = "avg_bid_deviation_change")
    private BigDecimal avgBidDeviationChange;
    
    @Column(name = "active_tenders")
    private Integer activeTenders;
    
    @Column(name = "active_tenders_change")
    private BigDecimal activeTendersChange;
    
    @Column(name = "flagged_anomalies")
    private Integer flaggedAnomalies;
    
    @Column(name = "flagged_anomalies_change")
    private Integer flaggedAnomaliesChange;
    
    @Column(name = "total_contractors")
    private Integer totalContractors;
    
    @Column(name = "contractors_blacklisted")
    private Integer contractorsBlacklisted;
    
    @Column(name = "active_projects")
    private Integer activeProjects;
    
    @Column(name = "projects_completed")
    private Integer projectsCompleted;
    
    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt = java.time.LocalDateTime.now();
}

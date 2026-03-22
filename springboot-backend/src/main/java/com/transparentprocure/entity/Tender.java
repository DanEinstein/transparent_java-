package com.transparentprocure.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tenders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Tender {
    
    @Id
    private String id;
    
    @Column(name = "tender_number", unique = true)
    private String tenderNumber;
    
    @Column(nullable = false)
    private String title;
    
    private String description;
    
    @Column(name = "procurement_entity")
    private String procurementEntity;
    
    private String category;
    
    @Column(name = "tender_value")
    private BigDecimal tenderValue;
    
    @Column(name = "published_date")
    private LocalDateTime publishedDate;
    
    @Column(name = "closing_date")
    private LocalDateTime closingDate;
    
    @Column(name = "award_date")
    private LocalDateTime awardDate;
    
    @Column(name = "awarded_contractor")
    private String awardedContractor;
    
    @Column(name = "award_value")
    private BigDecimal awardValue;
    
    private String status;
    
    @Column(name = "procurement_method")
    private String procurementMethod;
    
    @Column(name = "evaluation_criteria")
    private String evaluationCriteria;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();
}

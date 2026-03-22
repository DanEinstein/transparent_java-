package com.transparentprocure.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "contractors")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Contractor {
    
    @Id
    private String id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(name = "kra_pin", nullable = false)
    private String kraPin;
    
    @Column(name = "license_number", nullable = false)
    private String licenseNumber;
    
    @Column(name = "registration_date")
    private LocalDateTime registrationDate;
    
    @Column(nullable = false)
    private String category;
    
    @ElementCollection
    @CollectionTable(name = "contractor_subcategories", joinColumns = @JoinColumn(name = "contractor_id"))
    @Column(name = "subcategory")
    private List<String> subcategories;
    
    @Column(nullable = false)
    private String region;
    
    @Column(name = "contact_person")
    private String contactPerson;
    
    @Column(name = "contact_email")
    private String contactEmail;
    
    @Column(name = "contact_phone")
    private String contactPhone;
    
    private String address;
    
    private BigDecimal rating;
    
    @Column(name = "projects_completed")
    private Integer projectsCompleted;
    
    @Column(name = "active_projects")
    private Integer activeProjects;
    
    private Boolean blacklisted = false;
    
    @Column(name = "blacklist_reason")
    private String blacklistReason;
    
    @Column(name = "compliance_score")
    private Integer complianceScore;
    
    @Column(name = "financial_capacity")
    private BigDecimal financialCapacity;
    
    @Column(name = "last_activity")
    private LocalDateTime lastActivity;
    
    private String status;
}

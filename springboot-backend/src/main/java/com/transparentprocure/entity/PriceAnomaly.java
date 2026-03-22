package com.transparentprocure.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "price_anomalies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PriceAnomaly {
    
    @Id
    private String id;
    
    @Column(name = "tender_id", nullable = false)
    private String tenderId;
    
    @Column(name = "item_category", nullable = false)
    private String itemCategory;
    
    @Column(name = "quoted_price", nullable = false)
    private BigDecimal quotedPrice;
    
    @Column(name = "market_average", nullable = false)
    private BigDecimal marketAverage;
    
    private Double variance;
    
    private String unit;
    
    @Column(name = "tender_description")
    private String tenderDescription;
    
    private String contractor;
    
    @Column(name = "submitted_date")
    private LocalDateTime submittedDate;
    
    private String status;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}

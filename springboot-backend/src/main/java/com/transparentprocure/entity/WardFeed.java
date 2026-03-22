package com.transparentprocure.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ward_feed")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WardFeed {
    
    @Id
    private String id;
    
    @Column(nullable = false)
    private String ward;
    
    @Column(name = "event_type", nullable = false)
    private String eventType;
    
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    private BigDecimal amount;
    
    private LocalDateTime timestamp;
    
    private String priority;
    
    private String color;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}

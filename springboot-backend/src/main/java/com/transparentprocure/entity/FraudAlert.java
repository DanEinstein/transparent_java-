package com.transparentprocure.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "fraud_alerts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FraudAlert {

    @Id
    private String id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String severity;

    private String status;

    @Column(name = "detected_by")
    private String detectedBy;

    @Column(name = "detected_at")
    private LocalDateTime detectedAt;

    @ElementCollection(fetch = jakarta.persistence.FetchType.EAGER)
    @CollectionTable(
        name = "fraud_alert_tenders",
        joinColumns = @JoinColumn(name = "fraud_alert_id")
    )
    @Column(name = "tender_id")
    private List<String> affectedTenders;

    @ElementCollection(fetch = jakarta.persistence.FetchType.EAGER)
    @CollectionTable(
        name = "fraud_alert_contractors",
        joinColumns = @JoinColumn(name = "fraud_alert_id")
    )
    @Column(name = "contractor_name")
    private List<String> affectedContractors;

    @ElementCollection(fetch = jakarta.persistence.FetchType.EAGER)
    @CollectionTable(
        name = "fraud_alert_evidence",
        joinColumns = @JoinColumn(name = "fraud_alert_id")
    )
    @Column(name = "evidence_item")
    private List<String> evidence;

    @Column(name = "assigned_to")
    private String assignedTo;

    @Column(name = "resolution_notes")
    private String resolutionNotes;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();
}

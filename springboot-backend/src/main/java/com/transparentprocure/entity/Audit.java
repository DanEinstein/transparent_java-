package com.transparentprocure.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "audits")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Audit {

    @Id
    private String id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String type;

    private String status;

    @Column(name = "start_date")
    private LocalDateTime startDate;

    @Column(name = "end_date")
    private LocalDateTime endDate;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "audit_assignees",
        joinColumns = @JoinColumn(name = "audit_id")
    )
    @Column(name = "assignee_name")
    private List<String> assignedTo;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "audit_findings",
        joinColumns = @JoinColumn(name = "audit_id")
    )
    @Column(name = "finding_item")
    private List<String> findings;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "audit_recommendations",
        joinColumns = @JoinColumn(name = "audit_id")
    )
    @Column(name = "recommendation_item")
    private List<String> recommendations;

    @Column(name = "report_url")
    private String reportUrl;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;
}

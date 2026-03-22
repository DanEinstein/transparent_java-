package com.transparentprocure.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Report {

    @Id
    private String id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String type;

    private String category;

    private String period;

    @Column(name = "generated_at")
    private LocalDateTime generatedAt;

    @Column(name = "generated_by")
    private String generatedBy;

    private String status;

    @Column(name = "file_url")
    private String fileUrl;

    private String size;

    @Column(name = "page_count")
    private Integer pageCount;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "report_recipients",
        joinColumns = @JoinColumn(name = "report_id")
    )
    @Column(name = "recipient_name")
    private List<String> recipients;

    @Column(name = "access_level")
    private String accessLevel;
}

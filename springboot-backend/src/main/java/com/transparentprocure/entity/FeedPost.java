package com.transparentprocure.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "feed_posts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FeedPost {
    
    @Id
    private String id;
    
    @Column(name = "author_id", nullable = false)
    private String authorId;
    
    @Column(name = "author_name")
    private String authorName;
    
    @Column(name = "author_avatar", columnDefinition = "TEXT")
    private String authorAvatar;
    
    private Boolean verified;
    
    private String ward;
    
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String content;
    
    @Column(name = "reference_id")
    private String referenceId;
    
    private String status;
    
    private Integer likes;
    
    private Integer comments;
    
    private LocalDateTime timestamp;
    
    @Column(name = "geo_lat")
    private Double geoLat;
    
    @Column(name = "geo_lng")
    private Double geoLng;
    
    @Column(name = "geo_location")
    private String geoLocation;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}

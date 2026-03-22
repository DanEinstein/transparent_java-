package com.transparentprocure.repository;

import com.transparentprocure.entity.FeedPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FeedPostRepository extends JpaRepository<FeedPost, String> {
    
    List<FeedPost> findByWard(String ward);
    
    List<FeedPost> findByAuthorId(String authorId);
    
    List<FeedPost> findByStatus(String status);
    
    List<FeedPost> findByTimestampBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    List<FeedPost> findByWardOrderByTimestampDesc(String ward);
    
    List<FeedPost> findByVerifiedTrue();
    
    @Query("SELECT f FROM FeedPost f WHERE f.ward = ?1 ORDER BY f.timestamp DESC")
    List<FeedPost> findFeedByWardOrderByTimestampDesc(String ward);
    
    @Query("SELECT COUNT(f) FROM FeedPost f WHERE f.ward = ?1 AND f.timestamp >= ?2")
    Long countByWardAndTimestampAfter(String ward, LocalDateTime timestamp);
    
    @Query("SELECT f FROM FeedPost f WHERE f.likes > ?1 ORDER BY f.likes DESC")
    List<FeedPost> findPopularPosts(Integer minLikes);
}

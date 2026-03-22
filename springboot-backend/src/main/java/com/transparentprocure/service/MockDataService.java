package com.transparentprocure.service;

import com.transparentprocure.entity.*;
import com.transparentprocure.repository.*;
import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Database-backed service that provides mock data functionality.
 * This service now uses MySQL database instead of JSON files.
 */
@Service
@RequiredArgsConstructor
public class MockDataService {

    private static final Logger log = LoggerFactory.getLogger(
        MockDataService.class
    );

    private final ContractorRepository contractorRepository;
    private final TenderRepository tenderRepository;
    private final FraudAlertRepository fraudAlertRepository;
    private final AuditRepository auditRepository;
    private final ReportRepository reportRepository;
    private final WardRepository wardRepository;
    private final CountyRepository countyRepository;
    private final PriceAnomalyRepository priceAnomalyRepository;
    private final WardFeedRepository wardFeedRepository;
    private final FeedPostRepository feedPostRepository;
    private final DashboardStatsRepository dashboardStatsRepository;

    @PostConstruct
    public void init() {
        log.info("MockDataService initialized with database backend.");
    }

    /** Returns a list of maps based on the requested key from database. */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getList(String key) {
        try {
            switch (key) {
                case "contractorScores":
                    return convertContractorsToMaps(
                        contractorRepository.findAll()
                    );
                case "contractors":
                    return convertContractorsToMaps(
                        contractorRepository.findAll()
                    );
                case "priceAnomalies":
                    return convertPriceAnomaliesToMaps(
                        priceAnomalyRepository.findAll()
                    );
                case "wardFeed":
                    return convertWardFeedsToMaps(wardFeedRepository.findAll());
                case "feedPosts":
                    return convertFeedPostsToMaps(feedPostRepository.findAll());
                case "fraudAlerts":
                    return convertFraudAlertsToMaps(
                        fraudAlertRepository.findAll()
                    );
                case "audits":
                    return convertAuditsToMaps(auditRepository.findAll());
                case "reports":
                    return convertReportsToMaps(reportRepository.findAll());
                case "wards":
                    return convertWardsToMaps(wardRepository.findAll());
                case "counties":
                    return convertCountiesToMaps(countyRepository.findAll());
                default:
                    log.warn("Unknown key requested: {}", key);
                    return new ArrayList<>();
            }
        } catch (Exception e) {
            log.warn("Could not read '{}' as list: {}", key, e.getMessage());
            return new ArrayList<>();
        }
    }

    /** Returns a single map based on the requested key from database. */
    @Transactional(readOnly = true)
    public Map<String, Object> getObject(String key) {
        try {
            switch (key) {
                case "user":
                    return getUserObject();
                case "dashboardStats":
                    return convertDashboardStatsToMap(
                        dashboardStatsRepository.findFirstByOrderByUpdatedAtDesc()
                    );
                default:
                    log.warn("Unknown object key requested: {}", key);
                    return Map.of();
            }
        } catch (Exception e) {
            log.warn("Could not read '{}' as object: {}", key, e.getMessage());
            return Map.of();
        }
    }

    /** Returns all tenders from database. */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getTenders() {
        try {
            return convertTendersToMaps(tenderRepository.findAll());
        } catch (Exception e) {
            log.warn("Could not get tenders: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    /** Returns all citizen posts from database (using feedPosts). */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getPosts() {
        try {
            return convertFeedPostsToMaps(feedPostRepository.findAll());
        } catch (Exception e) {
            log.warn("Could not get posts: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    // Helper methods to convert entities to maps
    private Map<String, Object> getUserObject() {
        Map<String, Object> user = new HashMap<>();
        user.put("id", "usr_001");
        user.put("userId", "OVR-2024-001");
        user.put("email", "admin@transparentprocure.go.ke");
        user.put("name", "James Ochieng");
        user.put("role", "Senior Oversight Officer");
        user.put(
            "permissions",
            List.of(
                "dashboard",
                "feed",
                "registry",
                "fraud",
                "audit",
                "reports",
                "admin"
            )
        );
        user.put("department", "Public Procurement Regulatory Authority");
        user.put("createdAt", "2023-01-15T08:00:00.000Z");
        user.put("lastLogin", "2024-12-20T09:30:00.000Z");
        return user;
    }

    private List<Map<String, Object>> convertContractorsToMaps(
        List<Contractor> contractors
    ) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Contractor contractor : contractors) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", contractor.getId());
            map.put("name", contractor.getName());
            map.put("licenseNumber", contractor.getLicenseNumber());
            map.put("kraPin", contractor.getKraPin());
            map.put("registrationDate", contractor.getRegistrationDate());
            map.put("complianceScore", contractor.getComplianceScore());
            // Dashboard widgets expect these legacy aliases too
            map.put("trust_score", contractor.getComplianceScore());
            map.put("kra_pin", contractor.getKraPin());
            map.put("category", contractor.getCategory());
            map.put("region", contractor.getRegion());
            map.put("projectsCompleted", contractor.getProjectsCompleted());
            map.put("avgCompletionTime", "14 months"); // Default value
            map.put("complianceRating", contractor.getComplianceScore());
            map.put("lastProject", "Sample Project"); // Default value
            map.put("status", contractor.getStatus());
            result.add(map);
        }
        return result;
    }

    private List<Map<String, Object>> convertPriceAnomaliesToMaps(
        List<PriceAnomaly> anomalies
    ) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (PriceAnomaly anomaly : anomalies) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", anomaly.getId());
            map.put("tenderId", anomaly.getTenderId());
            map.put("itemCategory", anomaly.getItemCategory());
            map.put("quotedPrice", anomaly.getQuotedPrice());
            map.put("marketAverage", anomaly.getMarketAverage());
            map.put("variance", anomaly.getVariance());
            map.put("unit", anomaly.getUnit());
            map.put("tenderDescription", anomaly.getTenderDescription());
            map.put("contractor", anomaly.getContractor());
            map.put("submittedDate", anomaly.getSubmittedDate());
            map.put("status", anomaly.getStatus());
            result.add(map);
        }
        return result;
    }

    private List<Map<String, Object>> convertWardFeedsToMaps(
        List<WardFeed> feeds
    ) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (WardFeed feed : feeds) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", feed.getId());
            map.put("ward", feed.getWard());
            map.put("eventType", feed.getEventType());
            map.put("title", feed.getTitle());
            map.put("description", feed.getDescription());
            map.put("amount", feed.getAmount());
            map.put("timestamp", feed.getTimestamp());
            map.put("priority", feed.getPriority());
            map.put("color", feed.getColor());
            result.add(map);
        }
        return result;
    }

    private List<Map<String, Object>> convertFeedPostsToMaps(
        List<FeedPost> posts
    ) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (FeedPost post : posts) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", post.getId());

            Map<String, Object> author = new HashMap<>();
            author.put("id", post.getAuthorId());
            author.put("name", post.getAuthorName());
            author.put(
                "avatar",
                post.getAuthorAvatar() != null ? post.getAuthorAvatar() : ""
            );
            author.put("verified", Boolean.TRUE.equals(post.getVerified()));
            map.put("author", author);

            map.put("ward", post.getWard());
            // Expose ward as wardId and county so the Dashboard live feed and Feed page display it correctly
            map.put("wardId", post.getWard());
            map.put("county", post.getWard());
            map.put("title", post.getTitle());
            map.put("content", post.getContent());
            map.put("status", post.getStatus());
            map.put("likes", post.getLikes() != null ? post.getLikes() : 0);
            map.put(
                "comments",
                post.getComments() != null ? post.getComments() : 0
            );
            map.put("timestamp", post.getTimestamp());
            map.put("referenceId", post.getReferenceId());
            // Images are not stored in the DB yet — return empty list so the UI doesn't break
            map.put("images", new ArrayList<>());

            if (post.getGeoLat() != null && post.getGeoLng() != null) {
                Map<String, Object> geoTag = new HashMap<>();
                geoTag.put("lat", post.getGeoLat());
                geoTag.put("lng", post.getGeoLng());
                geoTag.put("location", post.getGeoLocation());
                map.put("geoTag", geoTag);
            }

            result.add(map);
        }
        return result;
    }

    private List<Map<String, Object>> convertFraudAlertsToMaps(
        List<FraudAlert> alerts
    ) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (FraudAlert alert : alerts) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", alert.getId());
            map.put("title", alert.getTitle());
            map.put("description", alert.getDescription());
            map.put("severity", alert.getSeverity());
            map.put("status", alert.getStatus());
            map.put("detectedBy", alert.getDetectedBy());
            map.put("detectedAt", alert.getDetectedAt());
            map.put("affectedTenders", alert.getAffectedTenders());
            map.put("affectedContractors", alert.getAffectedContractors());
            map.put("evidence", alert.getEvidence());
            map.put("assignedTo", alert.getAssignedTo());
            map.put("resolutionNotes", alert.getResolutionNotes());
            map.put("resolvedAt", alert.getResolvedAt());
            result.add(map);
        }
        return result;
    }

    private List<Map<String, Object>> convertAuditsToMaps(List<Audit> audits) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Audit audit : audits) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", audit.getId());
            map.put("title", audit.getTitle());
            map.put("description", audit.getDescription());
            map.put("type", audit.getType());
            map.put("status", audit.getStatus());
            map.put("startDate", audit.getStartDate());
            map.put("endDate", audit.getEndDate());
            map.put("assignedTo", audit.getAssignedTo());
            map.put("findings", audit.getFindings());
            map.put("recommendations", audit.getRecommendations());
            map.put("reportUrl", audit.getReportUrl());
            map.put("createdAt", audit.getCreatedAt());
            map.put("completedAt", audit.getCompletedAt());
            result.add(map);
        }
        return result;
    }

    private List<Map<String, Object>> convertReportsToMaps(
        List<Report> reports
    ) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Report report : reports) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", report.getId());
            map.put("title", report.getTitle());
            map.put("description", report.getDescription());
            map.put("type", report.getType());
            map.put("category", report.getCategory());
            map.put("period", report.getPeriod());
            map.put("generatedAt", report.getGeneratedAt());
            map.put("generatedBy", report.getGeneratedBy());
            map.put("status", report.getStatus());
            map.put("fileUrl", report.getFileUrl());
            map.put("size", report.getSize());
            map.put("pageCount", report.getPageCount());
            map.put("recipients", report.getRecipients());
            map.put("accessLevel", report.getAccessLevel());
            result.add(map);
        }
        return result;
    }

    private List<Map<String, Object>> convertWardsToMaps(List<Ward> wards) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Ward ward : wards) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", ward.getId());
            map.put("name", ward.getName());
            map.put("county", ward.getCounty());
            map.put("code", ward.getCode());
            result.add(map);
        }
        return result;
    }

    private List<Map<String, Object>> convertCountiesToMaps(
        List<County> counties
    ) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (County county : counties) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", county.getId());
            map.put("name", county.getName());
            map.put("code", county.getCode());
            result.add(map);
        }
        return result;
    }

    private List<Map<String, Object>> convertTendersToMaps(
        List<Tender> tenders
    ) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Tender tender : tenders) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", tender.getId());
            map.put("title", tender.getTitle());
            map.put("description", tender.getDescription());
            map.put("category", tender.getCategory());
            // Frontend expects these keys (from the original FastAPI JSON contract)
            map.put("county", tender.getProcurementEntity());
            map.put("value", tender.getTenderValue());
            map.put("benchmark_value", tender.getAwardValue());
            map.put("contractor_id", tender.getAwardedContractor());
            map.put("publishedDate", tender.getPublishedDate());
            map.put("closingDate", tender.getClosingDate());
            map.put("awardDate", tender.getAwardDate());
            map.put("status", tender.getStatus());
            map.put("procurementMethod", tender.getProcurementMethod());
            map.put("evaluationCriteria", tender.getEvaluationCriteria());
            result.add(map);
        }
        return result;
    }

    private Map<String, Object> convertDashboardStatsToMap(
        DashboardStats stats
    ) {
        if (stats == null) {
            return Map.of();
        }
        Map<String, Object> map = new HashMap<>();
        map.put("avgBidDeviation", stats.getAvgBidDeviation());
        map.put("avgBidDeviationChange", stats.getAvgBidDeviationChange());
        map.put("activeTenders", stats.getActiveTenders());
        map.put("activeTendersChange", stats.getActiveTendersChange());
        map.put("flaggedAnomalies", stats.getFlaggedAnomalies());
        map.put("flaggedAnomaliesChange", stats.getFlaggedAnomaliesChange());
        map.put("totalContractors", stats.getTotalContractors());
        map.put("contractorsBlacklisted", stats.getContractorsBlacklisted());
        map.put("activeProjects", stats.getActiveProjects());
        map.put("projectsCompleted", stats.getProjectsCompleted());
        return map;
    }
}

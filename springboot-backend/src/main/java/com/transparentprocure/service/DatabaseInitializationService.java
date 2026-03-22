package com.transparentprocure.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.transparentprocure.entity.*;
import com.transparentprocure.repository.*;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DatabaseInitializationService {

    private static final Logger log = LoggerFactory.getLogger(DatabaseInitializationService.class);

    private final ObjectMapper objectMapper;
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
    @Transactional
    public void initializeDatabase() {
        try {
            log.info("Starting database initialization...");
            
            // Load mock_data.json
            JsonNode mockData = loadMockData();
            
            // Initialize data in order to respect foreign key constraints
            initializeCounties(mockData);
            initializeWards(mockData);
            initializeContractors(mockData);
            initializeDashboardStats(mockData);
            initializePriceAnomalies(mockData);
            initializeFraudAlerts(mockData);
            initializeAudits(mockData);
            initializeReports(mockData);
            initializeWardFeed(mockData);
            initializeFeedPosts(mockData);
            initializeTenders();
            initializePosts();
            
            log.info("Database initialization completed successfully.");
        } catch (Exception e) {
            log.error("Failed to initialize database: {}", e.getMessage(), e);
        }
    }

    private JsonNode loadMockData() throws Exception {
        ClassPathResource resource = new ClassPathResource("data/mock_data.json");
        try (InputStream is = resource.getInputStream()) {
            return objectMapper.readTree(is);
        }
    }

    private void initializeCounties(JsonNode mockData) {
        if (countyRepository.count() == 0) {
            JsonNode counties = mockData.get("counties");
            if (counties != null && counties.isArray()) {
                List<County> countyList = new ArrayList<>();
                for (JsonNode county : counties) {
                    County entity = new County();
                    entity.setId(county.get("id").asText());
                    entity.setName(county.get("name").asText());
                    entity.setCode(county.get("code").asText());
                    countyList.add(entity);
                }
                countyRepository.saveAll(countyList);
                log.info("Initialized {} counties", countyList.size());
            }
        }
    }

    private void initializeWards(JsonNode mockData) {
        if (wardRepository.count() == 0) {
            JsonNode wards = mockData.get("wards");
            if (wards != null && wards.isArray()) {
                List<Ward> wardList = new ArrayList<>();
                for (JsonNode ward : wards) {
                    Ward entity = new Ward();
                    entity.setId(ward.get("id").asText());
                    entity.setName(ward.get("name").asText());
                    entity.setCounty(ward.get("county").asText());
                    entity.setCode(ward.get("code").asText());
                    wardList.add(entity);
                }
                wardRepository.saveAll(wardList);
                log.info("Initialized {} wards", wardList.size());
            }
        }
    }

    private void initializeContractors(JsonNode mockData) {
        if (contractorRepository.count() == 0) {
            JsonNode contractors = mockData.get("contractors");
            if (contractors != null && contractors.isArray()) {
                List<Contractor> contractorList = new ArrayList<>();
                for (JsonNode contractor : contractors) {
                    Contractor entity = new Contractor();
                    entity.setId(contractor.get("id").asText());
                    entity.setName(contractor.get("name").asText());
                    entity.setKraPin(contractor.get("kraPin").asText());
                    entity.setLicenseNumber(contractor.get("licenseNumber").asText());
                    entity.setRegistrationDate(parseDateTime(contractor.get("registrationDate")));
                    entity.setCategory(contractor.get("category").asText());
                    
                    // Handle subcategories array
                    List<String> subcategories = new ArrayList<>();
                    JsonNode subcategoriesNode = contractor.get("subcategories");
                    if (subcategoriesNode != null && subcategoriesNode.isArray()) {
                        for (JsonNode subcat : subcategoriesNode) {
                            subcategories.add(subcat.asText());
                        }
                    }
                    entity.setSubcategories(subcategories);
                    
                    entity.setRegion(contractor.get("region").asText());
                    entity.setContactPerson(contractor.get("contactPerson").asText());
                    entity.setContactEmail(contractor.get("contactEmail").asText());
                    entity.setContactPhone(contractor.get("contactPhone").asText());
                    entity.setAddress(contractor.get("address").asText());
                    entity.setRating(BigDecimal.valueOf(contractor.get("rating").asDouble()));
                    entity.setProjectsCompleted(contractor.get("projectsCompleted").asInt());
                    entity.setActiveProjects(contractor.get("activeProjects").asInt());
                    entity.setBlacklisted(contractor.get("blacklisted").asBoolean());
                    entity.setBlacklistReason(getTextOrNull(contractor.get("blacklistReason")));
                    entity.setComplianceScore(contractor.get("complianceScore").asInt());
                    entity.setFinancialCapacity(BigDecimal.valueOf(contractor.get("financialCapacity").asLong()));
                    entity.setLastActivity(parseDateTime(contractor.get("lastActivity")));
                    entity.setStatus(contractor.get("status").asText());
                    
                    contractorList.add(entity);
                }
                contractorRepository.saveAll(contractorList);
                log.info("Initialized {} contractors", contractorList.size());
            }
        }
    }

    private void initializeDashboardStats(JsonNode mockData) {
        if (dashboardStatsRepository.count() == 0) {
            JsonNode stats = mockData.get("dashboardStats");
            if (stats != null && stats.isObject()) {
                DashboardStats entity = new DashboardStats();
                entity.setId("dashboard_stats_001");
                entity.setAvgBidDeviation(BigDecimal.valueOf(stats.get("avgBidDeviation").asDouble()));
                entity.setAvgBidDeviationChange(BigDecimal.valueOf(stats.get("avgBidDeviationChange").asDouble()));
                entity.setActiveTenders(stats.get("activeTenders").asInt());
                entity.setActiveTendersChange(BigDecimal.valueOf(stats.get("activeTendersChange").asDouble()));
                entity.setFlaggedAnomalies(stats.get("flaggedAnomalies").asInt());
                entity.setFlaggedAnomaliesChange(stats.get("flaggedAnomaliesChange").asInt());
                entity.setTotalContractors(stats.get("totalContractors").asInt());
                entity.setContractorsBlacklisted(stats.get("contractorsBlacklisted").asInt());
                entity.setActiveProjects(stats.get("activeProjects").asInt());
                entity.setProjectsCompleted(stats.get("projectsCompleted").asInt());
                
                dashboardStatsRepository.save(entity);
                log.info("Initialized dashboard stats");
            }
        }
    }

    private void initializePriceAnomalies(JsonNode mockData) {
        if (priceAnomalyRepository.count() == 0) {
            JsonNode anomalies = mockData.get("priceAnomalies");
            if (anomalies != null && anomalies.isArray()) {
                List<PriceAnomaly> anomalyList = new ArrayList<>();
                for (JsonNode anomaly : anomalies) {
                    PriceAnomaly entity = new PriceAnomaly();
                    entity.setId(anomaly.get("id").asText());
                    entity.setTenderId(anomaly.get("tenderId").asText());
                    entity.setItemCategory(anomaly.get("itemCategory").asText());
                    entity.setQuotedPrice(BigDecimal.valueOf(anomaly.get("quotedPrice").asLong()));
                    entity.setMarketAverage(BigDecimal.valueOf(anomaly.get("marketAverage").asLong()));
                    entity.setVariance(anomaly.get("variance").asDouble());
                    entity.setUnit(anomaly.get("unit").asText());
                    entity.setTenderDescription(anomaly.get("tenderDescription").asText());
                    entity.setContractor(anomaly.get("contractor").asText());
                    entity.setSubmittedDate(parseDateTime(anomaly.get("submittedDate")));
                    entity.setStatus(anomaly.get("status").asText());
                    
                    anomalyList.add(entity);
                }
                priceAnomalyRepository.saveAll(anomalyList);
                log.info("Initialized {} price anomalies", anomalyList.size());
            }
        }
    }

    private void initializeFraudAlerts(JsonNode mockData) {
        if (fraudAlertRepository.count() == 0) {
            JsonNode alerts = mockData.get("fraudAlerts");
            if (alerts != null && alerts.isArray()) {
                List<FraudAlert> alertList = new ArrayList<>();
                for (JsonNode alert : alerts) {
                    FraudAlert entity = new FraudAlert();
                    entity.setId(alert.get("id").asText());
                    entity.setTitle(alert.get("title").asText());
                    entity.setDescription(alert.get("description").asText());
                    entity.setSeverity(alert.get("severity").asText());
                    entity.setStatus(alert.get("status").asText());
                    entity.setDetectedBy(alert.get("detectedBy").asText());
                    entity.setDetectedAt(parseDateTime(alert.get("detectedAt")));
                    
                    // Handle arrays
                    entity.setAffectedTenders(convertJsonNodeToStringList(alert.get("affectedTenders")));
                    entity.setAffectedContractors(convertJsonNodeToStringList(alert.get("affectedContractors")));
                    entity.setEvidence(convertJsonNodeToStringList(alert.get("evidence")));
                    
                    entity.setAssignedTo(alert.get("assignedTo").asText());
                    entity.setResolutionNotes(getTextOrNull(alert.get("resolutionNotes")));
                    entity.setResolvedAt(parseDateTime(alert.get("resolvedAt")));
                    
                    alertList.add(entity);
                }
                fraudAlertRepository.saveAll(alertList);
                log.info("Initialized {} fraud alerts", alertList.size());
            }
        }
    }

    private void initializeAudits(JsonNode mockData) {
        if (auditRepository.count() == 0) {
            JsonNode audits = mockData.get("audits");
            if (audits != null && audits.isArray()) {
                List<Audit> auditList = new ArrayList<>();
                for (JsonNode audit : audits) {
                    Audit entity = new Audit();
                    entity.setId(audit.get("id").asText());
                    entity.setTitle(audit.get("title").asText());
                    entity.setDescription(audit.get("description").asText());
                    entity.setType(audit.get("type").asText());
                    entity.setStatus(audit.get("status").asText());
                    entity.setStartDate(parseDateTime(audit.get("startDate")));
                    entity.setEndDate(parseDateTime(audit.get("endDate")));
                    
                    entity.setAssignedTo(convertJsonNodeToStringList(audit.get("assignedTo")));
                    entity.setFindings(convertJsonNodeToStringList(audit.get("findings")));
                    entity.setRecommendations(convertJsonNodeToStringList(audit.get("recommendations")));
                    
                    entity.setReportUrl(getTextOrNull(audit.get("reportUrl")));
                    entity.setCreatedAt(parseDateTime(audit.get("createdAt")));
                    entity.setCompletedAt(parseDateTime(audit.get("completedAt")));
                    
                    auditList.add(entity);
                }
                auditRepository.saveAll(auditList);
                log.info("Initialized {} audits", auditList.size());
            }
        }
    }

    private void initializeReports(JsonNode mockData) {
        if (reportRepository.count() == 0) {
            JsonNode reports = mockData.get("reports");
            if (reports != null && reports.isArray()) {
                List<Report> reportList = new ArrayList<>();
                for (JsonNode report : reports) {
                    Report entity = new Report();
                    entity.setId(report.get("id").asText());
                    entity.setTitle(report.get("title").asText());
                    entity.setDescription(report.get("description").asText());
                    entity.setType(report.get("type").asText());
                    entity.setCategory(report.get("category").asText());
                    entity.setPeriod(report.get("period").asText());
                    entity.setGeneratedAt(parseDateTime(report.get("generatedAt")));
                    entity.setGeneratedBy(report.get("generatedBy").asText());
                    entity.setStatus(report.get("status").asText());
                    entity.setFileUrl(getTextOrNull(report.get("fileUrl")));
                    entity.setSize(getTextOrNull(report.get("size")));
                    entity.setPageCount(report.get("pageCount").asInt());
                    entity.setRecipients(convertJsonNodeToStringList(report.get("recipients")));
                    entity.setAccessLevel(report.get("accessLevel").asText());
                    
                    reportList.add(entity);
                }
                reportRepository.saveAll(reportList);
                log.info("Initialized {} reports", reportList.size());
            }
        }
    }

    private void initializeWardFeed(JsonNode mockData) {
        if (wardFeedRepository.count() == 0) {
            JsonNode feedItems = mockData.get("wardFeed");
            if (feedItems != null && feedItems.isArray()) {
                List<WardFeed> feedList = new ArrayList<>();
                for (JsonNode feed : feedItems) {
                    WardFeed entity = new WardFeed();
                    entity.setId(feed.get("id").asText());
                    entity.setWard(feed.get("ward").asText());
                    entity.setEventType(feed.get("eventType").asText());
                    entity.setTitle(feed.get("title").asText());
                    entity.setDescription(feed.get("description").asText());
                    
                    JsonNode amountNode = feed.get("amount");
                    entity.setAmount(amountNode != null && !amountNode.isNull() ? 
                        BigDecimal.valueOf(amountNode.asLong()) : null);
                    
                    entity.setTimestamp(parseDateTime(feed.get("timestamp")));
                    entity.setPriority(feed.get("priority").asText());
                    entity.setColor(feed.get("color").asText());
                    
                    feedList.add(entity);
                }
                wardFeedRepository.saveAll(feedList);
                log.info("Initialized {} ward feed items", feedList.size());
            }
        }
    }

    private void initializeFeedPosts(JsonNode mockData) {
        if (feedPostRepository.count() == 0) {
            JsonNode posts = mockData.get("feedPosts");
            if (posts != null && posts.isArray()) {
                List<FeedPost> postList = new ArrayList<>();
                for (JsonNode post : posts) {
                    FeedPost entity = new FeedPost();
                    entity.setId(post.get("id").asText());
                    
                    JsonNode author = post.get("author");
                    if (author != null) {
                        entity.setAuthorId(author.get("id").asText());
                        entity.setAuthorName(author.get("name").asText());
                        entity.setAuthorAvatar(author.get("avatar").asText());
                        entity.setVerified(author.get("verified").asBoolean());
                    }
                    
                    entity.setWard(post.get("ward").asText());
                    entity.setTitle(post.get("title").asText());
                    entity.setContent(post.get("content").asText());
                    entity.setStatus(post.get("status").asText());
                    entity.setLikes(post.get("likes").asInt());
                    entity.setComments(post.get("comments").asInt());
                    entity.setTimestamp(parseDateTime(post.get("timestamp")));
                    entity.setReferenceId(getTextOrNull(post.get("referenceId")));
                    
                    JsonNode geoTag = post.get("geoTag");
                    if (geoTag != null) {
                        entity.setGeoLat(geoTag.get("lat").asDouble());
                        entity.setGeoLng(geoTag.get("lng").asDouble());
                        entity.setGeoLocation(geoTag.get("location").asText());
                    }
                    
                    postList.add(entity);
                }
                feedPostRepository.saveAll(postList);
                log.info("Initialized {} feed posts", postList.size());
            }
        }
    }

    private void initializeTenders() {
        if (tenderRepository.count() == 0) {
            try {
                ClassPathResource resource = new ClassPathResource("data/tender.json");
                try (InputStream is = resource.getInputStream()) {
                    JsonNode tenders = objectMapper.readTree(is);
                    if (tenders.isArray()) {
                        List<Tender> tenderList = new ArrayList<>();
                        for (JsonNode tender : tenders) {
                            Tender entity = new Tender();
                            entity.setId(tender.get("id").asText());
                            entity.setTenderNumber(tender.get("id").asText());
                            entity.setTitle(tender.get("title").asText());
                            entity.setDescription(getTextOrNull(tender.get("description")));
                            
                            JsonNode countyNode = tender.get("county");
                            // Store county in procurementEntity so we can expose it as `county` to the frontend
                            entity.setProcurementEntity(countyNode != null ? countyNode.asText() : "Unknown");
                            
                            entity.setCategory(getTextOrNull(tender.get("category")));
                            
                            JsonNode valueNode = tender.get("value");
                            entity.setTenderValue(valueNode != null ? BigDecimal.valueOf(valueNode.asLong()) : BigDecimal.ZERO);

                            // Persist the original `benchmark_value` from tender.json in awardValue for now
                            JsonNode benchmarkNode = tender.get("benchmark_value");
                            entity.setAwardValue(benchmarkNode != null ? BigDecimal.valueOf(benchmarkNode.asLong()) : BigDecimal.ZERO);
                            
                            entity.setPublishedDate(LocalDateTime.now().minusMonths(6));
                            entity.setClosingDate(LocalDateTime.now().minusMonths(5));
                            entity.setAwardDate(LocalDateTime.now().minusMonths(4));
                            entity.setAwardedContractor(getTextOrNull(tender.get("contractor_id")));
                            entity.setStatus(tender.get("status") != null ? tender.get("status").asText().toLowerCase() : "unknown");
                            entity.setProcurementMethod("Open Tender");
                            entity.setEvaluationCriteria("Technical and Financial Evaluation");
                            
                            tenderList.add(entity);
                        }
                        tenderRepository.saveAll(tenderList);
                        log.info("Initialized {} tenders", tenderList.size());
                    }
                }
            } catch (Exception e) {
                log.warn("Failed to load tender data: {}", e.getMessage());
            }
        }
    }

    private void initializePosts() {
        if (feedPostRepository.count() <= 3) { // Only load if we have minimal data
            try {
                ClassPathResource resource = new ClassPathResource("data/posts.json");
                try (InputStream is = resource.getInputStream()) {
                    JsonNode posts = objectMapper.readTree(is);
                    if (posts.isArray()) {
                        List<FeedPost> postList = new ArrayList<>();
                        for (JsonNode post : posts) {
                            FeedPost entity = new FeedPost();
                            entity.setId(post.get("id").asText());
                            
                            JsonNode author = post.get("author");
                            if (author != null) {
                                String authorId = getTextOrNull(author.get("id"));
                                if (authorId == null) {
                                    authorId = "author_" + entity.getId();
                                }
                                entity.setAuthorId(authorId);
                                entity.setAuthorName(getTextOrNull(author.get("name")));
                                entity.setAuthorAvatar(getTextOrNull(author.get("avatar")));
                                entity.setVerified(author.get("verified") != null ? author.get("verified").asBoolean() : false);
                            } else {
                                // Set default values if no author information
                                entity.setAuthorId("unknown_" + entity.getId());
                                entity.setAuthorName("Unknown Author");
                                entity.setAuthorAvatar("");
                                entity.setVerified(false);
                            }
                            
                            entity.setWard(getTextOrNull(post.get("ward")) != null ? getTextOrNull(post.get("ward")) : getTextOrNull(post.get("wardId")));
                            entity.setTitle(getTextOrNull(post.get("title")));
                            entity.setContent(getTextOrNull(post.get("content")));
                            entity.setStatus(getTextOrNull(post.get("status")));
                            entity.setLikes(post.get("likes") != null ? post.get("likes").asInt() : 0);
                            entity.setComments(post.get("comments") != null ? post.get("comments").asInt() : 0);
                            entity.setTimestamp(parseDateTime(post.get("timestamp")));
                            entity.setReferenceId(getTextOrNull(post.get("referenceId")));
                            
                            JsonNode geoTag = post.get("geoTag");
                            if (geoTag != null) {
                                entity.setGeoLat(geoTag.get("lat") != null ? geoTag.get("lat").asDouble() : 0.0);
                                entity.setGeoLng(geoTag.get("lng") != null ? geoTag.get("lng").asDouble() : 0.0);
                                entity.setGeoLocation(getTextOrNull(geoTag.get("location")));
                            }
                            
                            postList.add(entity);
                        }
                        feedPostRepository.saveAll(postList);
                        log.info("Initialized {} additional posts", postList.size());
                    }
                }
            } catch (Exception e) {
                log.warn("Failed to load posts data: {}", e.getMessage());
            }
        }
    }

    // Helper methods
    private LocalDateTime parseDateTime(JsonNode node) {
        if (node == null || node.isNull()) return null;
        return Instant.parse(node.asText()).atZone(ZoneId.of("UTC")).toLocalDateTime();
    }

    private String getTextOrNull(JsonNode node) {
        return (node != null && !node.isNull()) ? node.asText() : null;
    }

    private List<String> convertJsonNodeToStringList(JsonNode node) {
        List<String> result = new ArrayList<>();
        if (node != null && node.isArray()) {
            for (JsonNode item : node) {
                result.add(item.asText());
            }
        }
        return result;
    }
}

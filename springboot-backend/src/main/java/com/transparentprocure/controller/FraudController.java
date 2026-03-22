package com.transparentprocure.controller;

import com.transparentprocure.dto.ApiResponse;
import com.transparentprocure.dto.PaginatedResponse;
import com.transparentprocure.dto.request.CreateAlertRequest;
import com.transparentprocure.dto.request.ResolveAlertRequest;
import com.transparentprocure.dto.request.UpdateAlertRequest;
import com.transparentprocure.service.MockDataService;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/fraud")
public class FraudController {

    private final MockDataService mockData;

    public FraudController(MockDataService mockData) {
        this.mockData = mockData;
    }

    @GetMapping("/alerts")
    public PaginatedResponse<Map<String, Object>> getAlerts(
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {

        List<Map<String, Object>> alerts = mockData.getList("fraudAlerts");

        if (severity != null && !severity.isBlank()) {
            final String sev = severity.toLowerCase();
            alerts = alerts.stream()
                    .filter(a -> sev.equals(String.valueOf(a.getOrDefault("severity", "")).toLowerCase()))
                    .collect(Collectors.toList());
        }
        if (status != null && !status.isBlank()) {
            final String st = status.toLowerCase();
            alerts = alerts.stream()
                    .filter(a -> st.equals(String.valueOf(a.getOrDefault("status", "")).toLowerCase()))
                    .collect(Collectors.toList());
        }

        int total = alerts.size();
        int start = (page - 1) * limit;
        int end = Math.min(start + limit, total);
        List<Map<String, Object>> page_ = start >= total ? List.of() : alerts.subList(start, end);
        return new PaginatedResponse<>(page_, total, page, limit, "alerts", "Fraud alerts retrieved");
    }

    @GetMapping("/alerts/{alertId}")
    public ApiResponse<Map<String, Object>> getAlert(@PathVariable String alertId) {
        return mockData.getList("fraudAlerts").stream()
                .filter(a -> alertId.equals(a.get("id")))
                .findFirst()
                .map(a -> ApiResponse.success(a, "Alert details retrieved"))
                .orElse(ApiResponse.error("Alert not found", 404));
    }

    @PostMapping("/alerts")
    @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public ApiResponse<Map<String, Object>> createAlert(@RequestBody CreateAlertRequest req) {
        Map<String, Object> alert = new LinkedHashMap<>();
        alert.put("id", "fraud_" + Instant.now().getEpochSecond());
        alert.put("title", req.getTitle());
        alert.put("description", req.getDescription());
        alert.put("severity", req.getSeverity());
        alert.put("detectedBy", req.getDetectedBy());
        alert.put("affectedTenders", req.getAffectedTenders());
        alert.put("affectedContractors", req.getAffectedContractors());
        alert.put("evidence", req.getEvidence());
        alert.put("status", "open");
        alert.put("detectedAt", Instant.now().toString());
        alert.put("assignedTo", null);
        alert.put("resolutionNotes", null);
        alert.put("resolvedAt", null);
        return ApiResponse.success(201, alert, "Fraud alert created");
    }

    @PutMapping("/alerts/{alertId}")
    public ApiResponse<Map<String, Object>> updateAlert(
            @PathVariable String alertId,
            @RequestBody UpdateAlertRequest req) {
        return mockData.getList("fraudAlerts").stream()
                .filter(a -> alertId.equals(a.get("id")))
                .findFirst()
                .map(a -> {
                    Map<String, Object> updated = new LinkedHashMap<>(a);
                    if (req.getTitle() != null)
                        updated.put("title", req.getTitle());
                    if (req.getDescription() != null)
                        updated.put("description", req.getDescription());
                    if (req.getSeverity() != null)
                        updated.put("severity", req.getSeverity());
                    if (req.getAssignedTo() != null)
                        updated.put("assignedTo", req.getAssignedTo());
                    return ApiResponse.success(updated, "Alert updated successfully");
                })
                .orElse(ApiResponse.error("Alert not found", 404));
    }

    @PatchMapping("/alerts/{alertId}/resolve")
    public ApiResponse<Map<String, Object>> resolveAlert(
            @PathVariable String alertId,
            @RequestBody(required = false) ResolveAlertRequest req) {
        return mockData.getList("fraudAlerts").stream()
                .filter(a -> alertId.equals(a.get("id")))
                .findFirst()
                .map(a -> {
                    Map<String, Object> updated = new LinkedHashMap<>(a);
                    updated.put("status", "resolved");
                    updated.put("resolutionNotes", req != null ? req.getResolutionNotes() : "");
                    updated.put("resolvedAt", Instant.now().toString());
                    return ApiResponse.success(updated, "Alert resolved successfully");
                })
                .orElse(ApiResponse.error("Alert not found", 404));
    }

    @GetMapping("/patterns")
    public ApiResponse<List<?>> getPatterns() {
        return ApiResponse.success(List.of(), "Fraud patterns retrieved");
    }

    @GetMapping("/risk-assessment/{tenderId}")
    public ApiResponse<Map<String, Object>> getRiskAssessment(@PathVariable String tenderId) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("riskLevel", "medium");
        result.put("score", 65);
        result.put("factors", List.of(
                Map.of("factor", "Bid history", "weight", 30, "impact", "medium"),
                Map.of("factor", "Financial capacity", "weight", 25, "impact", "low"),
                Map.of("factor", "Compliance record", "weight", 45, "impact", "high")));
        result.put("recommendations", List.of("Monitor closely", "Verify documentation"));
        return ApiResponse.success(result, "Risk assessment retrieved");
    }
}

package com.transparentprocure.controller;

import com.transparentprocure.dto.ApiResponse;
import com.transparentprocure.dto.PaginatedResponse;
import com.transparentprocure.dto.request.CreateAuditRequest;
import com.transparentprocure.service.MockDataService;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/audit")
public class AuditController {

    private final MockDataService mockData;

    public AuditController(MockDataService mockData) {
        this.mockData = mockData;
    }

    @GetMapping("/audits")
    public PaginatedResponse<Map<String, Object>> getAudits(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {

        List<Map<String, Object>> audits = mockData.getList("audits");

        if (type != null && !type.isBlank()) {
            final String t = type.toLowerCase();
            audits = audits.stream()
                    .filter(a -> t.equals(String.valueOf(a.getOrDefault("type", "")).toLowerCase()))
                    .collect(Collectors.toList());
        }
        if (status != null && !status.isBlank()) {
            final String st = status.toLowerCase();
            audits = audits.stream()
                    .filter(a -> st.equals(String.valueOf(a.getOrDefault("status", "")).toLowerCase()))
                    .collect(Collectors.toList());
        }

        int total = audits.size();
        int start = (page - 1) * limit;
        int end = Math.min(start + limit, total);
        List<Map<String, Object>> page_ = start >= total ? List.of() : audits.subList(start, end);
        return new PaginatedResponse<>(page_, total, page, limit, "audits", "Audits retrieved");
    }

    @GetMapping("/audits/{auditId}")
    public ApiResponse<Map<String, Object>> getAudit(@PathVariable String auditId) {
        return mockData.getList("audits").stream()
                .filter(a -> auditId.equals(a.get("id")))
                .findFirst()
                .map(a -> ApiResponse.success(a, "Audit details retrieved"))
                .orElse(ApiResponse.error("Audit not found", 404));
    }

    @PostMapping("/audits")
    @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public ApiResponse<Map<String, Object>> createAudit(@RequestBody CreateAuditRequest req) {
        Map<String, Object> audit = new LinkedHashMap<>();
        audit.put("id", "audit_" + Instant.now().getEpochSecond());
        audit.put("title", req.getTitle());
        audit.put("description", req.getDescription());
        audit.put("type", req.getType());
        audit.put("startDate", req.getStartDate());
        audit.put("endDate", req.getEndDate());
        audit.put("assignedTo", req.getAssignedTo());
        audit.put("scope", req.getScope());
        audit.put("status", "pending");
        audit.put("findings", new ArrayList<>());
        audit.put("recommendations", new ArrayList<>());
        audit.put("reportUrl", null);
        audit.put("createdAt", Instant.now().toString());
        audit.put("completedAt", null);
        return ApiResponse.success(201, audit, "Audit created successfully");
    }

    @PutMapping("/audits/{auditId}")
    public ApiResponse<Map<String, Object>> updateAudit(
            @PathVariable String auditId,
            @RequestBody Map<String, Object> updates) {
        return mockData.getList("audits").stream()
                .filter(a -> auditId.equals(a.get("id")))
                .findFirst()
                .map(a -> {
                    Map<String, Object> updated = new LinkedHashMap<>(a);
                    updates.forEach((k, v) -> {
                        if (v != null)
                            updated.put(k, v);
                    });
                    return ApiResponse.success(updated, "Audit updated successfully");
                })
                .orElse(ApiResponse.error("Audit not found", 404));
    }

    @GetMapping("/trail/{entityType}/{entityId}")
    public ApiResponse<List<?>> getAuditTrail(
            @PathVariable String entityType,
            @PathVariable String entityId) {
        return ApiResponse.success(List.of(),
                "Audit trail for " + entityType + "/" + entityId + " retrieved");
    }

    @GetMapping("/export")
    public ApiResponse<Map<String, Object>> exportAuditReport(
            @RequestParam(defaultValue = "pdf") String format,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status) {
        return ApiResponse.success(
                Map.of("downloadUrl", "", "format", format),
                "Export endpoint ready — implement file generation");
    }
}

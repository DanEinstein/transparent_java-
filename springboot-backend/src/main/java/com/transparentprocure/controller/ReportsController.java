package com.transparentprocure.controller;

import com.transparentprocure.dto.ApiResponse;
import com.transparentprocure.dto.PaginatedResponse;
import com.transparentprocure.dto.request.GenerateReportRequest;
import com.transparentprocure.service.MockDataService;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/reports")
public class ReportsController {

    private final MockDataService mockData;

    public ReportsController(MockDataService mockData) {
        this.mockData = mockData;
    }

    @GetMapping("")
    public PaginatedResponse<Map<String, Object>> getReports(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {

        List<Map<String, Object>> reports = mockData.getList("reports");

        if (type != null && !type.isBlank()) {
            final String t = type.toLowerCase();
            reports = reports.stream()
                    .filter(r -> t.equals(String.valueOf(r.getOrDefault("type", "")).toLowerCase()))
                    .collect(Collectors.toList());
        }
        if (category != null && !category.isBlank()) {
            final String cat = category.toLowerCase();
            reports = reports.stream()
                    .filter(r -> cat.equals(String.valueOf(r.getOrDefault("category", "")).toLowerCase()))
                    .collect(Collectors.toList());
        }

        int total = reports.size();
        int start = (page - 1) * limit;
        int end = Math.min(start + limit, total);
        List<Map<String, Object>> page_ = start >= total ? List.of() : reports.subList(start, end);
        return new PaginatedResponse<>(page_, total, page, limit, "reports", "Reports retrieved");
    }

    @GetMapping("/templates")
    public ApiResponse<List<Map<String, Object>>> getTemplates() {
        List<Map<String, Object>> templates = List.of(
                Map.of("id", "tpl_001", "name", "Blacklist Summary", "type", "summary", "category", "blacklist"),
                Map.of("id", "tpl_002", "name", "Fraud Monthly", "type", "monthly", "category", "fraud"),
                Map.of("id", "tpl_003", "name", "Compliance Annual", "type", "annual", "category", "compliance"),
                Map.of("id", "tpl_004", "name", "Compliance Monthly", "type", "monthly", "category", "compliance"),
                Map.of("id", "tpl_005", "name", "Compliance Quarterly", "type", "quarterly", "category", "compliance"));
        return ApiResponse.success(templates, "Report templates retrieved");
    }

    @PostMapping("/generate")
    @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public ApiResponse<Map<String, Object>> generateReport(@RequestBody GenerateReportRequest req) {
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("id", "report_" + Instant.now().getEpochSecond());
        report.put("title", req.getTitle());
        report.put("description", "Auto-generated " + req.getType() + " report for " + req.getPeriod());
        report.put("type", req.getType());
        report.put("category", req.getCategory());
        report.put("period", req.getPeriod());
        report.put("generatedAt", Instant.now().toString());
        report.put("generatedBy", "System");
        report.put("status", "generating");
        report.put("fileUrl", null);
        report.put("size", null);
        report.put("pageCount", null);
        report.put("recipients", req.getRecipients());
        report.put("accessLevel", "restricted");
        return ApiResponse.success(201, report, "Report generation started");
    }

    @GetMapping("/{reportId}")
    public ApiResponse<Map<String, Object>> getReport(@PathVariable String reportId) {
        return mockData.getList("reports").stream()
                .filter(r -> reportId.equals(r.get("id")))
                .findFirst()
                .map(r -> ApiResponse.success(r, "Report details retrieved"))
                .orElse(ApiResponse.error("Report not found", 404));
    }

    @GetMapping("/{reportId}/export")
    public ApiResponse<Map<String, Object>> exportReport(
            @PathVariable String reportId,
            @RequestParam(defaultValue = "pdf") String format) {
        return mockData.getList("reports").stream()
                .filter(r -> reportId.equals(r.get("id")))
                .findFirst()
                .map(r -> ApiResponse.success(
                        Map.of("reportId", reportId, "format", format,
                                "downloadUrl", r.getOrDefault("fileUrl", "")),
                        "Export ready"))
                .orElse(ApiResponse.error("Report not found", 404));
    }
}

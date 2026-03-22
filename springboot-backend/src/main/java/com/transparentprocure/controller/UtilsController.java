package com.transparentprocure.controller;

import com.transparentprocure.dto.ApiResponse;
import com.transparentprocure.service.MockDataService;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/utils")
public class UtilsController {

    private final MockDataService mockData;

    public UtilsController(MockDataService mockData) {
        this.mockData = mockData;
    }

    @PostMapping("/upload")
    public ApiResponse<Map<String, Object>> uploadFile() {
        // File upload is a placeholder — storage layer not implemented yet
        return ApiResponse.success(
                Map.of("url", "/uploads/general/file",
                        "filename", "file",
                        "size", 0,
                        "type", "application/octet-stream"),
                "File uploaded successfully");
    }

    @GetMapping("/search")
    public ApiResponse<Map<String, Object>> search(
            @RequestParam String q,
            @RequestParam(required = false) String type) {

        String query = q.toLowerCase();
        List<Map<String, Object>> results = new ArrayList<>();

        // Search contractors
        if (type == null || type.equals("contractor")) {
            for (Map<String, Object> c : mockData.getList("contractors")) {
                String json = c.toString().toLowerCase();
                if (json.contains(query)) {
                    results.add(Map.of(
                            "id", String.valueOf(c.get("id")),
                            "type", "contractor",
                            "title", String.valueOf(c.getOrDefault("name", "")),
                            "description", c.getOrDefault("category", "") + " — " + c.getOrDefault("region", ""),
                            "url", "/registry/contractors/" + c.get("id")));
                }
            }
        }

        // Search fraud alerts
        if (type == null || type.equals("fraud")) {
            for (Map<String, Object> a : mockData.getList("fraudAlerts")) {
                String json = a.toString().toLowerCase();
                if (json.contains(query)) {
                    String desc = String.valueOf(a.getOrDefault("description", ""));
                    results.add(Map.of(
                            "id", String.valueOf(a.get("id")),
                            "type", "fraud_alert",
                            "title", String.valueOf(a.getOrDefault("title", "")),
                            "description", desc.length() > 100 ? desc.substring(0, 100) : desc,
                            "url", "/fraud/alerts/" + a.get("id")));
                }
            }
        }

        // Search audits
        if (type == null || type.equals("audit")) {
            for (Map<String, Object> a : mockData.getList("audits")) {
                String json = a.toString().toLowerCase();
                if (json.contains(query)) {
                    String desc = String.valueOf(a.getOrDefault("description", ""));
                    results.add(Map.of(
                            "id", String.valueOf(a.get("id")),
                            "type", "audit",
                            "title", String.valueOf(a.getOrDefault("title", "")),
                            "description", desc.length() > 100 ? desc.substring(0, 100) : desc,
                            "url", "/audit/audits/" + a.get("id")));
                }
            }
        }

        // Search reports
        if (type == null || type.equals("report")) {
            for (Map<String, Object> r : mockData.getList("reports")) {
                String json = r.toString().toLowerCase();
                if (json.contains(query)) {
                    String desc = String.valueOf(r.getOrDefault("description", ""));
                    results.add(Map.of(
                            "id", String.valueOf(r.get("id")),
                            "type", "report",
                            "title", String.valueOf(r.getOrDefault("title", "")),
                            "description", desc.length() > 100 ? desc.substring(0, 100) : desc,
                            "url", "/reports/" + r.get("id")));
                }
            }
        }

        List<Map<String, Object>> limited = results.stream().limit(10).collect(Collectors.toList());
        return ApiResponse.success(Map.of("results", limited), "Search results retrieved");
    }

    @GetMapping("/wards")
    public ApiResponse<List<Map<String, Object>>> getWards() {
        return ApiResponse.success(mockData.getList("wards"), "Wards retrieved");
    }

    @GetMapping("/counties")
    public ApiResponse<List<Map<String, Object>>> getCounties() {
        return ApiResponse.success(mockData.getList("counties"), "Counties retrieved");
    }
}

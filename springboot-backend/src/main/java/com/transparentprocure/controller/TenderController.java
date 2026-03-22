package com.transparentprocure.controller;

import com.transparentprocure.dto.ApiResponse;
import com.transparentprocure.service.MockDataService;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping
public class TenderController {

    private final MockDataService mockData;

    public TenderController(MockDataService mockData) {
        this.mockData = mockData;
    }

    @GetMapping("/tenders")
    public Map<String, Object> getTenders(
            @RequestParam(defaultValue = "0") int skip,
            @RequestParam(defaultValue = "100") int limit,
            @RequestParam(required = false) String county,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status) {

        List<Map<String, Object>> tenders = mockData.getTenders();

        if (county != null && !county.isBlank()) {
            final String c = county.toLowerCase();
            tenders = tenders.stream()
                    .filter(t -> c.equals(String.valueOf(t.getOrDefault("county", "")).toLowerCase()))
                    .collect(Collectors.toList());
        }
        if (category != null && !category.isBlank()) {
            final String cat = category.toLowerCase();
            tenders = tenders.stream()
                    .filter(t -> cat.equals(String.valueOf(t.getOrDefault("category", "")).toLowerCase()))
                    .collect(Collectors.toList());
        }
        if (status != null && !status.isBlank()) {
            final String st = status.toLowerCase();
            tenders = tenders.stream()
                    .filter(t -> st.equals(String.valueOf(t.getOrDefault("status", "")).toLowerCase()))
                    .collect(Collectors.toList());
        }

        // Apply risk flags
        for (Map<String, Object> t : tenders) {
            if (t.get("title") == null || String.valueOf(t.get("title")).isBlank()) {
                t.put("title", t.getOrDefault("name", "Untitled Project"));
            }
            t.put("is_demo_data", true);
            double val = toDouble(t.getOrDefault("value", 0));
            double bench = toDouble(t.getOrDefault("benchmark_value", 1));
            if (bench == 0)
                bench = 1;
            if (val / bench > 1.5) {
                t.put("risk_flag", "High Price Anomaly");
                t.put("is_critical", true);
            } else {
                t.put("is_critical", false);
            }
        }

        int total = tenders.size();
        int end = Math.min(skip + limit, total);
        List<Map<String, Object>> page = skip >= total ? List.of() : tenders.subList(skip, end);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", total);
        result.put("skip", skip);
        result.put("limit", limit);
        result.put("data", page);
        return result;
    }

    @GetMapping("/tender/{tenderId}")
    public ApiResponse<Map<String, Object>> getTender(@PathVariable String tenderId) {
        return mockData.getTenders().stream()
                .filter(t -> tenderId.equals(t.get("id")))
                .findFirst()
                .map(t -> {
                    t.put("is_demo_data", true);
                    return ApiResponse.success(t, "Tender retrieved");
                })
                .orElse(ApiResponse.error("Tender " + tenderId + " not found", 404));
    }

    @GetMapping("/posts")
    public List<Map<String, Object>> getPosts(@RequestParam(required = false) String wardId) {
        List<Map<String, Object>> all = mockData.getPosts();
        if (wardId == null || wardId.isBlank() || wardId.equals("All Activities")) {
            return all;
        }
        return all.stream().filter(p -> {
            String wi = wardId;
            return wi.equals(p.get("wardId"))
                    || (p.get("county") != null && wi.contains(String.valueOf(p.get("county"))))
                    || wi.equals(p.get("category"));
        }).collect(Collectors.toList());
    }

    @GetMapping("/contractors")
    public List<Map<String, Object>> getContractors() {
        // Replaces the top-level /api/contractors route with trust scores
        List<Map<String, Object>> contractors = mockData.getList("contractors");
        for (Map<String, Object> c : contractors) {
            // Simple trust score approximation from mock data
            int score = toInt(c.getOrDefault("complianceScore", 0));
            c.put("trust_score", score);
            if (score >= 80) {
                c.put("risk_level", "Low");
            } else if (score >= 50) {
                c.put("risk_level", "Medium");
            } else {
                c.put("risk_level", "High (Blacklist Warning)");
            }
        }
        return contractors;
    }

    @GetMapping("/payments")
    public Map<String, Object> getPayments(@RequestParam(required = false) String county) {
        // Payments not present in mock_data.json — return empty list
        return Map.of("data", List.of());
    }

    @GetMapping("/counties")
    public List<Map<String, Object>> getCountiesSummary() {
        List<Map<String, Object>> tenders = mockData.getTenders();
        Map<String, Map<String, Object>> stats = new LinkedHashMap<>();
        for (Map<String, Object> t : tenders) {
            String name = String.valueOf(t.getOrDefault("county", "Unknown"));
            stats.computeIfAbsent(name, k -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("name", k);
                m.put("tender_count", 0);
                m.put("total_value", 0.0);
                return m;
            });
            Map<String, Object> entry = stats.get(name);
            entry.put("tender_count", toInt(entry.get("tender_count")) + 1);
            entry.put("total_value", toDouble(entry.get("total_value")) + toDouble(t.getOrDefault("value", 0)));
        }
        return new ArrayList<>(stats.values());
    }

    // ---- helpers ----
    private double toDouble(Object o) {
        if (o == null)
            return 0;
        try {
            return Double.parseDouble(o.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private int toInt(Object o) {
        if (o == null)
            return 0;
        try {
            return Integer.parseInt(o.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}

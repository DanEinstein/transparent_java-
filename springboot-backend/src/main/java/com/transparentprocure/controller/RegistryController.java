package com.transparentprocure.controller;

import com.transparentprocure.dto.ApiResponse;
import com.transparentprocure.dto.PaginatedResponse;
import com.transparentprocure.dto.request.BlacklistRequest;
import com.transparentprocure.dto.request.CreateContractorRequest;
import com.transparentprocure.service.MockDataService;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/registry")
public class RegistryController {

    private final MockDataService mockData;

    public RegistryController(MockDataService mockData) {
        this.mockData = mockData;
    }

    @GetMapping("/contractors")
    public PaginatedResponse<Map<String, Object>> getContractors(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {

        List<Map<String, Object>> contractors = mockData.getList("contractors");

        if (search != null && !search.isBlank()) {
            final String q = search.toLowerCase();
            contractors = contractors.stream()
                    .filter(c -> String.valueOf(c.getOrDefault("name", "")).toLowerCase().contains(q)
                            || String.valueOf(c.getOrDefault("kraPin", "")).toLowerCase().contains(q))
                    .collect(Collectors.toList());
        }
        if (category != null && !category.isBlank()) {
            final String cat = category.toLowerCase();
            contractors = contractors.stream()
                    .filter(c -> cat.equals(String.valueOf(c.getOrDefault("category", "")).toLowerCase()))
                    .collect(Collectors.toList());
        }
        if (region != null && !region.isBlank()) {
            final String reg = region.toLowerCase();
            contractors = contractors.stream()
                    .filter(c -> reg.equals(String.valueOf(c.getOrDefault("region", "")).toLowerCase()))
                    .collect(Collectors.toList());
        }
        if (status != null && !status.isBlank()) {
            final String st = status.toLowerCase();
            contractors = contractors.stream()
                    .filter(c -> st.equals(String.valueOf(c.getOrDefault("status", "")).toLowerCase()))
                    .collect(Collectors.toList());
        }

        int total = contractors.size();
        int start = (page - 1) * limit;
        int end = Math.min(start + limit, total);
        List<Map<String, Object>> page_ = start >= total ? List.of() : contractors.subList(start, end);
        return new PaginatedResponse<>(page_, total, page, limit, "contractors", "Contractors retrieved");
    }

    @GetMapping("/contractors/{contractorId}")
    public ApiResponse<Map<String, Object>> getContractor(@PathVariable String contractorId) {
        return mockData.getList("contractors").stream()
                .filter(c -> contractorId.equals(c.get("id")))
                .findFirst()
                .map(c -> ApiResponse.success(c, "Contractor details retrieved"))
                .orElse(ApiResponse.error("Contractor not found", 404));
    }

    @PostMapping("/contractors")
    @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public ApiResponse<Map<String, Object>> createContractor(@RequestBody CreateContractorRequest req) {
        Map<String, Object> c = new LinkedHashMap<>();
        c.put("id", "contr_" + Instant.now().getEpochSecond());
        c.put("name", req.getName());
        c.put("kraPin", req.getKraPin());
        c.put("licenseNumber", req.getLicenseNumber());
        c.put("category", req.getCategory());
        c.put("subcategories", req.getSubcategories());
        c.put("region", req.getRegion());
        c.put("contactPerson", req.getContactPerson());
        c.put("contactEmail", req.getContactEmail());
        c.put("contactPhone", req.getContactPhone());
        c.put("address", req.getAddress());
        c.put("financialCapacity", req.getFinancialCapacity());
        c.put("registrationDate", Instant.now().toString());
        c.put("rating", 0);
        c.put("projectsCompleted", 0);
        c.put("activeProjects", 0);
        c.put("blacklisted", false);
        c.put("blacklistReason", null);
        c.put("complianceScore", 0);
        c.put("lastActivity", Instant.now().toString());
        c.put("status", "active");
        return ApiResponse.success(201, c, "Contractor created successfully");
    }

    @PutMapping("/contractors/{contractorId}")
    public ApiResponse<Map<String, Object>> updateContractor(
            @PathVariable String contractorId,
            @RequestBody Map<String, Object> updates) {
        return mockData.getList("contractors").stream()
                .filter(c -> contractorId.equals(c.get("id")))
                .findFirst()
                .map(c -> {
                    Map<String, Object> updated = new LinkedHashMap<>(c);
                    updates.forEach((k, v) -> {
                        if (v != null)
                            updated.put(k, v);
                    });
                    return ApiResponse.success(updated, "Contractor updated successfully");
                })
                .orElse(ApiResponse.error("Contractor not found", 404));
    }

    @DeleteMapping("/contractors/{contractorId}")
    public ApiResponse<Void> deleteContractor(@PathVariable String contractorId) {
        Optional<Map<String, Object>> found = mockData.getList("contractors").stream()
                .filter(c -> contractorId.equals(c.get("id")))
                .findFirst();
        if (found.isEmpty())
            return ApiResponse.error("Contractor not found", 404);
        return ApiResponse.success("Contractor deleted successfully");
    }

    @PostMapping("/contractors/{contractorId}/blacklist")
    public ApiResponse<Map<String, Object>> blacklistContractor(
            @PathVariable String contractorId,
            @RequestBody BlacklistRequest req) {
        return mockData.getList("contractors").stream()
                .filter(c -> contractorId.equals(c.get("id")))
                .findFirst()
                .map(c -> {
                    Map<String, Object> updated = new LinkedHashMap<>(c);
                    updated.put("blacklisted", true);
                    updated.put("blacklistReason", req.getReason());
                    updated.put("status", "blacklisted");
                    return ApiResponse.success(updated, "Contractor blacklisted successfully");
                })
                .orElse(ApiResponse.error("Contractor not found", 404));
    }

    @GetMapping("/blacklisted")
    public ApiResponse<List<Map<String, Object>>> getBlacklisted() {
        List<Map<String, Object>> blacklisted = mockData.getList("contractors").stream()
                .filter(c -> Boolean.TRUE.equals(c.get("blacklisted")))
                .collect(Collectors.toList());
        return ApiResponse.success(blacklisted, "Blacklisted contractors retrieved");
    }
}

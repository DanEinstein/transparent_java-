package com.transparentprocure.controller;

import com.transparentprocure.dto.ApiResponse;
import com.transparentprocure.service.MockDataService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final MockDataService mockData;

    public DashboardController(MockDataService mockData) {
        this.mockData = mockData;
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> getStats() {
        return ApiResponse.success(mockData.getObject("dashboardStats"), "Dashboard stats retrieved");
    }

    @GetMapping("/contractor-scores")
    public ApiResponse<List<Map<String, Object>>> getContractorScores() {
        return ApiResponse.success(mockData.getList("contractorScores"), "Contractor scores retrieved");
    }

    @GetMapping("/anomalies")
    public ApiResponse<List<Map<String, Object>>> getAnomalies() {
        return ApiResponse.success(mockData.getList("priceAnomalies"), "Anomalies retrieved");
    }

    @GetMapping("/recent-activities")
    public ApiResponse<List<?>> getRecentActivities() {
        return ApiResponse.success(List.of(), "Recent activities retrieved");
    }

    @GetMapping("/ward-feed")
    public ApiResponse<List<Map<String, Object>>> getWardFeed() {
        return ApiResponse.success(mockData.getList("wardFeed"), "Ward feed retrieved");
    }
}

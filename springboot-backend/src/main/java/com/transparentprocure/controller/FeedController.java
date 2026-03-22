package com.transparentprocure.controller;

import com.transparentprocure.dto.ApiResponse;
import com.transparentprocure.dto.PaginatedResponse;
import com.transparentprocure.dto.request.CreatePostRequest;
import com.transparentprocure.service.MockDataService;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/feed")
public class FeedController {

    private final MockDataService mockData;

    public FeedController(MockDataService mockData) {
        this.mockData = mockData;
    }

    @GetMapping("/ward/{wardId}")
    public ApiResponse<List<Map<String, Object>>> getWardFeed(@PathVariable String wardId) {
        List<Map<String, Object>> citizenPosts = mockData.getPosts();
        List<Map<String, Object>> mockPosts = mockData.getList("feedPosts");
        List<Map<String, Object>> all = new ArrayList<>();
        all.addAll(citizenPosts);
        all.addAll(mockPosts);

        List<Map<String, Object>> filtered = all.stream()
                .filter(p -> {
                    String ward = String.valueOf(p.getOrDefault("ward", "")).toLowerCase();
                    String wardIdField = String.valueOf(p.getOrDefault("wardId", "")).toLowerCase();
                    return ward.contains(wardId.toLowerCase()) || wardIdField.contains(wardId.toLowerCase());
                })
                .collect(Collectors.toList());

        return ApiResponse.success(filtered, "Ward feed retrieved");
    }

    @GetMapping("/posts")
    public PaginatedResponse<Map<String, Object>> getPosts(
            @RequestParam(required = false) String wardId,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {

        List<Map<String, Object>> citizenPosts = mockData.getPosts();
        List<Map<String, Object>> mockPosts = mockData.getList("feedPosts");
        List<Map<String, Object>> posts = new ArrayList<>();
        posts.addAll(citizenPosts);
        posts.addAll(mockPosts);

        if (wardId != null && !wardId.isBlank() && !wardId.equals("All Activities")) {
            final String wi = wardId;
            posts = posts.stream().filter(p -> wi.equalsIgnoreCase(String.valueOf(p.get("ward")))
                    || wi.equalsIgnoreCase(String.valueOf(p.get("wardId")))
                    || (p.get("county") != null && wi.contains(String.valueOf(p.get("county"))))
                    || wi.equalsIgnoreCase(String.valueOf(p.get("category")))).collect(Collectors.toList());
        }

        if (category != null && !category.isBlank()) {
            final String cat = category.toLowerCase();
            posts = posts.stream()
                    .filter(p -> cat.equals(String.valueOf(p.getOrDefault("category", "")).toLowerCase()))
                    .collect(Collectors.toList());
        }

        int total = posts.size();
        int start = (page - 1) * limit;
        int end = Math.min(start + limit, total);
        List<Map<String, Object>> page_ = start >= total ? List.of() : posts.subList(start, end);
        return new PaginatedResponse<>(page_, total, page, limit, "posts", "Feed posts retrieved");
    }

    @PostMapping("/posts")
    @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public ApiResponse<Map<String, Object>> createPost(@RequestBody CreatePostRequest req) {
        Map<String, Object> user = mockData.getObject("user");
        Map<String, Object> author = Map.of(
                "id", user.getOrDefault("id", "usr_001"),
                "name", user.getOrDefault("name", "Unknown"),
                "avatar", "",
                "verified", true);
        Map<String, Object> post = new LinkedHashMap<>();
        post.put("id", "post_" + Instant.now().getEpochSecond());
        post.put("author", author);
        post.put("ward", req.getWard());
        post.put("title", req.getTitle());
        post.put("content", req.getContent());
        post.put("images", req.getImages());
        post.put("status", req.getStatus());
        post.put("likes", 0);
        post.put("comments", 0);
        post.put("timestamp", Instant.now().toString());
        post.put("referenceId", null);
        post.put("geoTag", req.getGeoTag() != null ? req.getGeoTag() : null);
        return ApiResponse.success(201, post, "Post created successfully");
    }
}

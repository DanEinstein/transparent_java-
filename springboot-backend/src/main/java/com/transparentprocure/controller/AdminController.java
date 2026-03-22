package com.transparentprocure.controller;

import com.transparentprocure.dto.ApiResponse;
import com.transparentprocure.model.User;
import com.transparentprocure.repository.UserRepository;
import org.springframework.lang.NonNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;

    public AdminController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/users")
    public ApiResponse<List<Map<String, Object>>> getAllUsers() {
        List<Map<String, Object>> users = userRepository.findAll().stream()
                .map(this::sanitizeUser)
                .collect(Collectors.toList());
        
        return ApiResponse.success(users, "All users retrieved");
    }

    @PostMapping("/users/{userId}/deactivate")
    public ApiResponse<Void> deactivateUser(@PathVariable @NonNull Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setIsActive(false);
        userRepository.save(user);
        
        return ApiResponse.success("User deactivated successfully");
    }

    @PostMapping("/users/{userId}/activate")
    public ApiResponse<Void> activateUser(@PathVariable @NonNull Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setIsActive(true);
        userRepository.save(user);
        
        return ApiResponse.success("User activated successfully");
    }

    @PostMapping("/users/{userId}/verify")
    public ApiResponse<Void> verifyUser(@PathVariable @NonNull Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setIsVerified(true);
        userRepository.save(user);
        
        return ApiResponse.success("User verified successfully");
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> getSystemStats() {
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countByIsActiveTrue();
        long verifiedUsers = userRepository.countByIsVerifiedTrue();
        
        Map<String, Object> stats = Map.of(
            "totalUsers", totalUsers,
            "activeUsers", activeUsers,
            "verifiedUsers", verifiedUsers,
            "inactiveUsers", totalUsers - activeUsers,
            "unverifiedUsers", totalUsers - verifiedUsers
        );
        
        return ApiResponse.success(stats, "System statistics retrieved");
    }

    private Map<String, Object> sanitizeUser(User user) {
        return Map.of(
            "id", user.getId(),
            "firstName", user.getFirstName(),
            "lastName", user.getLastName(),
            "preferredUsername", user.getPreferredUsername(),
            "email", user.getEmail(),
            "role", user.getRole(),
            "isActive", user.getIsActive(),
            "isVerified", user.getIsVerified(),
            "createdAt", user.getCreatedAt(),
            "lastLogin", user.getLastLogin()
        );
    }
}

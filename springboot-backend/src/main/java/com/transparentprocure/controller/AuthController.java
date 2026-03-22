package com.transparentprocure.controller;

import com.transparentprocure.dto.ApiResponse;
import com.transparentprocure.dto.request.LoginRequest;
import com.transparentprocure.dto.request.RegisterRequest;
import com.transparentprocure.model.User;
import com.transparentprocure.repository.UserRepository;
import com.transparentprocure.security.JwtTokenUtil;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenUtil jwtTokenUtil;
    private final AuthenticationManager authenticationManager;

    public AuthController(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        JwtTokenUtil jwtTokenUtil,
        AuthenticationManager authenticationManager
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenUtil = jwtTokenUtil;
        this.authenticationManager = authenticationManager;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Map<String, Object>> register(
        @Valid @RequestBody RegisterRequest req
    ) {
        if (!req.getPassword().equals(req.getConfirmPassword())) {
            return ApiResponse.error("Passwords do not match!", 400);
        }
        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            return ApiResponse.error("Email is already registered!", 400);
        }
        if (
            userRepository
                .findByPreferredUsername(req.getPreferredUsername())
                .isPresent()
        ) {
            return ApiResponse.error("Username is already taken!", 400);
        }

        User user = new User();
        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setPreferredUsername(req.getPreferredUsername());
        user.setDateOfBirth(req.getDateOfBirth());
        user.setCountry(req.getCountry());
        user.setCounty(req.getCounty());
        user.setMobilePhone(req.getMobilePhone());
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole("CITIZEN");
        user.setPermissions(List.of("read", "write_own"));
        user.setIsVerified(false);
        user.setIsActive(true);

        userRepository.save(user);

        String token = jwtTokenUtil.generateToken(
            user.getEmail(),
            user.getId(),
            user.getRole()
        );

        return ApiResponse.success(
            201,
            Map.<String, Object>of("user", sanitize(user), "token", token),
            "Registration successful"
        );
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(
        @RequestBody LoginRequest req
    ) {
        if (
            req.getUserId() == null ||
            req.getUserId().isBlank() ||
            req.getPassword() == null ||
            req.getPassword().isBlank()
        ) {
            return ApiResponse.error("Invalid credentials", 401);
        }

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    req.getUserId(),
                    req.getPassword()
                )
            );
        } catch (Exception ex) {
            return ApiResponse.error("Invalid credentials", 401);
        }

        UserDetails principal = (UserDetails) authentication.getPrincipal();

        Optional<User> userOpt = userRepository.findByEmail(
            principal.getUsername()
        );
        if (userOpt.isEmpty()) {
            return ApiResponse.error("User not found", 404);
        }

        User user = userOpt.get();

        if (!user.getIsActive()) {
            return ApiResponse.error("Account is deactivated", 401);
        }

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        String token = jwtTokenUtil.generateToken(
            user.getEmail(),
            user.getId(),
            user.getRole()
        );

        return ApiResponse.success(
            Map.<String, Object>of("user", sanitize(user), "token", token),
            "Login successful"
        );
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        return ApiResponse.success("Logout successful");
    }

    @PostMapping("/refresh")
    public ApiResponse<Map<String, String>> refresh(
        @RequestHeader(
            value = "Authorization",
            required = false
        ) String authHeader
    ) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ApiResponse.error("Invalid token", 401);
        }

        String token = authHeader.substring(7);

        if (!jwtTokenUtil.isTokenValid(token)) {
            return ApiResponse.error("Invalid or expired token", 401);
        }

        String email = jwtTokenUtil.extractUsername(token);
        Long userId = jwtTokenUtil.extractUserId(token);
        String role = jwtTokenUtil.extractRole(token);

        String newToken = jwtTokenUtil.generateToken(email, userId, role);

        return ApiResponse.success(
            Map.of("token", newToken),
            "Token refreshed"
        );
    }

    /**
     * Returns the currently authenticated user's profile.
     * The JWT filter sets the Spring Security Authentication context for this endpoint,
     * so we simply read the principal instead of manually parsing the token header.
     */
    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> me(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ApiResponse.error("Unauthorized", 401);
        }

        String email = authentication.getName(); // email is used as the username in CustomUserDetailsService

        return userRepository
            .findByEmail(email)
            .map(user ->
                ApiResponse.success(
                    Map.<String, Object>of("user", sanitize(user)),
                    "User data retrieved"
                )
            )
            .orElse(ApiResponse.error("User not found", 404));
    }

    private Map<String, Object> sanitize(User user) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("firstName", user.getFirstName());
        map.put("lastName", user.getLastName());
        map.put("preferredUsername", user.getPreferredUsername());
        map.put("name", user.getFirstName() + " " + user.getLastName());
        map.put("dateOfBirth", user.getDateOfBirth());
        map.put("country", user.getCountry());
        map.put("county", user.getCounty());
        map.put("mobilePhone", user.getMobilePhone());
        map.put("email", user.getEmail());
        map.put("role", user.getRole());
        map.put("permissions", user.getPermissions());
        map.put("isActive", user.getIsActive());
        map.put("isVerified", user.getIsVerified());
        map.put("lastLogin", user.getLastLogin());
        map.put("createdAt", user.getCreatedAt());
        return map;
    }
}

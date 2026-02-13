package com.surveyplatform.surveymanagement.controller;

import com.surveyplatform.surveymanagement.dto.response.ApiResponse;
import com.surveyplatform.surveymanagement.security.JwtTokenProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Generate JWT tokens for testing")
public class AuthController {

    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping("/token")
    @Operation(summary = "Generate a test JWT token")
    public ResponseEntity<ApiResponse<Map<String, String>>> generateToken(
            @RequestParam(defaultValue = "test-user-001") String userId,
            @RequestParam(defaultValue = "test@example.com") String email,
            @RequestParam(defaultValue = "ADMIN,SURVEY_CREATOR") String roles) {
        
        List<String> roleList = List.of(roles.split(","));
        String token = jwtTokenProvider.generateToken(userId, email, roleList);
        
        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "token", token,
                "type", "Bearer",
                "userId", userId,
                "email", email,
                "roles", roles
        )));
    }

    @GetMapping("/token/admin")
    @Operation(summary = "Get a pre-configured Admin token")
    public ResponseEntity<ApiResponse<Map<String, String>>> getAdminToken() {
        String token = jwtTokenProvider.generateToken(
                "admin-001", 
                "admin@surveyplatform.com", 
                List.of("ADMIN", "SURVEY_CREATOR")
        );
        
        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "token", token,
                "type", "Bearer",
                "usage", "Authorization: Bearer " + token
        )));
    }

    @GetMapping("/token/user")
    @Operation(summary = "Get a pre-configured User token")
    public ResponseEntity<ApiResponse<Map<String, String>>> getUserToken() {
        String token = jwtTokenProvider.generateToken(
                "user-001", 
                "user@surveyplatform.com", 
                List.of("SURVEY_CREATOR")
        );
        
        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "token", token,
                "type", "Bearer",
                "usage", "Authorization: Bearer " + token
        )));
    }
}
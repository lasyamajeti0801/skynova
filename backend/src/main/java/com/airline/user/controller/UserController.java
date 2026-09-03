package com.airline.user.controller;

import com.airline.common.dto.ApiResponse;
import com.airline.common.dto.PageResponse;
import com.airline.common.enums.UserStatus;
import com.airline.common.utils.SecurityUtils;
import com.airline.exception.UnauthorizedException;
import com.airline.user.dto.UserManagementDto;
import com.airline.user.dto.UserProfileDto;
import com.airline.user.entity.LoginHistory;
import com.airline.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for self-service profile queries and administrative user account management.
 */
@RestController
@RequestMapping("/api/users")
@Tag(name = "User Management", description = "Endpoints for user profile operations and administrative access management")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    @Operation(summary = "Get currently authenticated user's profile")
    public ResponseEntity<ApiResponse<UserProfileDto>> getCurrentProfile() {
        String email = SecurityUtils.getCurrentUserEmail()
                .orElseThrow(() -> new UnauthorizedException("User is not authenticated"));
        UserProfileDto profile = userService.getCurrentUserProfile(email);
        return ResponseEntity.ok(ApiResponse.ok(profile));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update currently authenticated user's personal details")
    public ResponseEntity<ApiResponse<UserProfileDto>> updateProfile(
            @Valid @RequestBody UserProfileDto dto) {
        String email = SecurityUtils.getCurrentUserEmail()
                .orElseThrow(() -> new UnauthorizedException("User is not authenticated"));
        UserProfileDto updated = userService.updateUserProfile(email, dto);
        return ResponseEntity.ok(ApiResponse.ok("Profile updated successfully", updated));
    }

    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Paginated list of all system users (Super Admin only)")
    public ResponseEntity<ApiResponse<PageResponse<UserProfileDto>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        PageResponse<UserProfileDto> users = userService.getAllUsers(PageRequest.of(page, size, sort));
        return ResponseEntity.ok(ApiResponse.ok(users));
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Search users by email, first name, or last name (Super Admin only)")
    public ResponseEntity<ApiResponse<PageResponse<UserProfileDto>>> searchUsers(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<UserProfileDto> results = userService.searchUsers(query, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.ok(results));
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Provision a new administrative or operational user (Super Admin only)")
    public ResponseEntity<ApiResponse<UserProfileDto>> createUser(
            @Valid @RequestBody UserManagementDto dto) {
        UserProfileDto created = userService.createUserByAdmin(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("User created successfully", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Update employee role assignments and attributes (Super Admin only)")
    public ResponseEntity<ApiResponse<UserProfileDto>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserManagementDto dto) {
        UserProfileDto updated = userService.updateUserByAdmin(id, dto);
        return ResponseEntity.ok(ApiResponse.ok("User updated successfully", updated));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Activate, suspend, or lock a user account (Super Admin only)")
    public ResponseEntity<ApiResponse<Void>> toggleStatus(
            @PathVariable Long id,
            @RequestParam UserStatus status) {
        userService.toggleUserStatus(id, status);
        return ResponseEntity.ok(ApiResponse.ok("User status updated to " + status));
    }

    @GetMapping("/{id}/login-history")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Fetch authentication history for a given user account (Super Admin only)")
    public ResponseEntity<ApiResponse<PageResponse<LoginHistory>>> getUserLoginHistory(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        PageResponse<LoginHistory> history = userService.getUserLoginHistory(id, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.ok(history));
    }
}

package com.ecommerce.usermanagement.controller;

import com.ecommerce.shared.dto.ApiResponse;
import com.ecommerce.shared.dto.UserDto;
import com.ecommerce.shared.enums.UserRole;
import com.ecommerce.usermanagement.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users/admin")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Admin User Management", description = "Admin-only user management endpoints")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserService userService;

    @GetMapping
    @Operation(summary = "Get all users", description = "Get a list of all registered users (Admin only)")
    public ResponseEntity<ApiResponse<List<UserDto>>> getAllUsers() {
        log.debug("Admin: Get all users");
        List<UserDto> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    @PutMapping("/{userId}/role")
    @Operation(summary = "Update user role", description = "Change a user's role (Admin only)")
    public ResponseEntity<ApiResponse<UserDto>> updateUserRole(
            @PathVariable Long userId, @RequestParam UserRole role) {
        log.debug("Admin: Update role for user {} to {}", userId, role);
        UserDto updatedUser = userService.updateUserRole(userId, role);
        return ResponseEntity.ok(ApiResponse.success(updatedUser, "User role updated successfully"));
    }

    @PutMapping("/{userId}/status")
    @Operation(summary = "Toggle user status", description = "Enable or disable a user account (Admin only)")
    public ResponseEntity<ApiResponse<UserDto>> toggleUserStatus(
            @PathVariable Long userId, @RequestParam boolean enabled) {
        log.debug("Admin: Set user {} status to {}", userId, enabled);
        UserDto updatedUser = userService.toggleUserStatus(userId, enabled);
        String message = enabled ? "User enabled successfully" : "User disabled successfully";
        return ResponseEntity.ok(ApiResponse.success(updatedUser, message));
    }

    @DeleteMapping("/{userId}")
    @Operation(summary = "Delete user", description = "Delete a user account (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long userId) {
        log.debug("Admin: Delete user {}", userId);
        userService.deleteUser(userId);
        return ResponseEntity.ok(ApiResponse.success(null, "User deleted successfully"));
    }
}

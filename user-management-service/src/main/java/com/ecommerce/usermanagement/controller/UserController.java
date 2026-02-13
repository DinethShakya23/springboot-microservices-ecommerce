package com.ecommerce.usermanagement.controller;

import com.ecommerce.shared.dto.ApiResponse;
import com.ecommerce.shared.dto.UserDto;
import com.ecommerce.usermanagement.dto.ChangePasswordRequest;
import com.ecommerce.usermanagement.dto.UpdateProfileRequest;
import com.ecommerce.usermanagement.entity.User;
import com.ecommerce.usermanagement.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "User Profile", description = "User profile management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Get current user", description = "Get the currently authenticated user's profile")
    public ResponseEntity<ApiResponse<UserDto>> getCurrentUser(@AuthenticationPrincipal User user) {
        log.debug("Get profile for user: {}", user.getUsername());
        UserDto userDto = userService.getCurrentUser(user);
        return ResponseEntity.ok(ApiResponse.success(userDto));
    }

    @PutMapping("/me")
    @Operation(summary = "Update profile", description = "Update the current user's profile information")
    public ResponseEntity<ApiResponse<UserDto>> updateProfile(
            @AuthenticationPrincipal User user, @Valid @RequestBody UpdateProfileRequest request) {
        log.debug("Update profile for user: {}", user.getUsername());
        UserDto updatedUser = userService.updateProfile(user, request);
        return ResponseEntity.ok(ApiResponse.success(updatedUser, "Profile updated successfully"));
    }

    @PostMapping("/me/change-password")
    @Operation(summary = "Change password", description = "Change the current user's password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @AuthenticationPrincipal User user, @Valid @RequestBody ChangePasswordRequest request) {
        log.debug("Change password for user: {}", user.getUsername());
        userService.changePassword(user, request);
        return ResponseEntity.ok(ApiResponse.success(null, "Password changed successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID", description = "Get a user's public profile by ID")
    public ResponseEntity<ApiResponse<UserDto>> getUserById(@PathVariable Long id) {
        log.debug("Get user by id: {}", id);
        UserDto userDto = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success(userDto));
    }
}

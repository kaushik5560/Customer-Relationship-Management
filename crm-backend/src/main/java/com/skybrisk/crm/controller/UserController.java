package com.skybrisk.crm.controller;

import com.skybrisk.crm.dto.auth.UserResponse;
import com.skybrisk.crm.model.Role;
import com.skybrisk.crm.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "2. Users", description = "Logged-in user profile and team directory endpoints")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    @Operation(summary = "Get logged-in user profile")
    public ResponseEntity<UserResponse> getMe() {
        return ResponseEntity.ok(userService.getCurrentUserProfile());
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List users (Admin only) - useful for assigning leads, customers, tasks, and sales")
    public ResponseEntity<List<UserResponse>> getUsers(@RequestParam(required = false) Role role) {
        return ResponseEntity.ok(userService.getUsers(role));
    }
}

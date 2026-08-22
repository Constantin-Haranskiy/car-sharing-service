package com.car.service.core.controller;

import com.car.service.core.dto.UpdateUserInfoRequestDto;
import com.car.service.core.dto.UpdateUserRoleRequestDto;
import com.car.service.core.dto.UserDetailedDto;
import com.car.service.core.dto.UserDto;
import com.car.service.core.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
@Tag(name = "User management", description = "Endpoints for managing users")
public class UserController {
    private final UserService userService;

    @PostMapping("/{id}/role")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Update user role", description = "Assigns a new role to the user by id."
            + " Available to managers only")
    public UserDetailedDto updateUserRole(
            @Valid @RequestBody UpdateUserRoleRequestDto updateUserRoleRequestDto,
            @PathVariable("id") Long userId) {
        return userService.updateUserRole(updateUserRoleRequestDto, userId);
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    @Operation(summary = "Get current user info", description = "Returns profile information of "
            + "the authenticated user")
    public UserDto getUserInfo(Authentication authentication) {
        return userService.getUserInfo(authentication);
    }

    @PatchMapping("/me")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    @Operation(summary = "Update current user info", description =
            "Updates profile information of the authenticated user, " + "including password")
    public UserDto updateUserInfo(Authentication authentication,
                                  @Valid @RequestBody UpdateUserInfoRequestDto requestDto) {
        return userService.updateUserInfo(authentication, requestDto);
    }
}

package com.car.service.core.controller;

import com.car.service.core.dto.LoginUserRequestDto;
import com.car.service.core.dto.LoginUserResponseDto;
import com.car.service.core.dto.RegisterUserRequestDto;
import com.car.service.core.dto.UserDto;
import com.car.service.core.exception.RegistrationException;
import com.car.service.core.service.AuthenticationService;
import com.car.service.core.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
@Tag(name = "Authentication management", description = "Endpoints for user registration and login")
public class AuthenticationController {
    private final AuthenticationService authenticationService;
    private final UserService userService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register user", description = "Creates a new user account with the "
            + "CUSTOMER role")
    public UserDto registerUser(@RequestBody @Valid RegisterUserRequestDto requestDto)
            throws RegistrationException {
        return userService.register(requestDto);
    }

    @PostMapping("/login")
    @Operation(summary = "Login user", description = "Authenticates an existing user and returns "
            + "a JWT access token")
    public LoginUserResponseDto loginUser(@RequestBody @Valid LoginUserRequestDto requestDto) {
        return authenticationService.authenticate(requestDto);
    }
}

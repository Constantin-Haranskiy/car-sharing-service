package com.car.service.core.service.impl;

import com.car.service.core.dto.LoginUserRequestDto;
import com.car.service.core.dto.LoginUserResponseDto;
import com.car.service.core.service.AuthenticationService;
import com.car.service.core.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Override
    public LoginUserResponseDto authenticate(LoginUserRequestDto loginUserRequestDto) {
        Authentication authenticate = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginUserRequestDto.getEmail(),
                        loginUserRequestDto.getPassword()));

        String token = jwtUtil.generateToken(authenticate.getName());
        LoginUserResponseDto loginUserResponseDto = new LoginUserResponseDto();
        loginUserResponseDto.setToken(token);

        return loginUserResponseDto;
    }
}

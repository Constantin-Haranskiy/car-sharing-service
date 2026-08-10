package com.car.service.core.service;

import com.car.service.core.dto.LoginUserRequestDto;
import com.car.service.core.dto.LoginUserResponseDto;

public interface AuthenticationService {
    LoginUserResponseDto authenticate(LoginUserRequestDto loginUserRequestDto);
}

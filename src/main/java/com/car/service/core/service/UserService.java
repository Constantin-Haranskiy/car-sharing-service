package com.car.service.core.service;

import com.car.service.core.dto.RegisterUserRequestDto;
import com.car.service.core.dto.UpdateUserInfoRequestDto;
import com.car.service.core.dto.UpdateUserRoleRequestDto;
import com.car.service.core.dto.UserDetailedDto;
import com.car.service.core.dto.UserDto;
import com.car.service.core.exception.RegistrationException;
import org.springframework.security.core.Authentication;

public interface UserService {
    UserDto register(RegisterUserRequestDto registerUserRequestDto) throws RegistrationException;

    UserDetailedDto updateUserRole(UpdateUserRoleRequestDto updateUserRoleRequestDto, Long userId);

    UserDto getUserInfo(Authentication authentication);

    UserDto updateUserInfo(Authentication authentication,
                           UpdateUserInfoRequestDto updateUserInfoRequestDto);
}

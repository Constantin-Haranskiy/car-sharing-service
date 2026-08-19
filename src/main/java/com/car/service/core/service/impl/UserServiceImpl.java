package com.car.service.core.service.impl;

import com.car.service.core.dto.RegisterUserRequestDto;
import com.car.service.core.dto.UpdateUserInfoRequestDto;
import com.car.service.core.dto.UpdateUserRoleRequestDto;
import com.car.service.core.dto.UserDetailedDto;
import com.car.service.core.dto.UserDto;
import com.car.service.core.exception.EntityNotFoundException;
import com.car.service.core.exception.RegistrationException;
import com.car.service.core.mapper.UserMapper;
import com.car.service.core.model.Role;
import com.car.service.core.model.User;
import com.car.service.core.repository.RoleRepository;
import com.car.service.core.repository.UserRepository;
import com.car.service.core.service.UserService;
import com.car.service.core.util.UserUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserUtil userUtil;

    @Override
    public UserDto register(RegisterUserRequestDto registerUserRequestDto)
            throws RegistrationException {
        if (userRepository.existsByEmail(registerUserRequestDto.getEmail())) {
            throw new RegistrationException(
                    "User with email: " + registerUserRequestDto.getEmail() + " already exists");
        }

        Role role = roleRepository.findByName(Role.RoleName.CUSTOMER)
                .orElseThrow(() -> new EntityNotFoundException(
                        Role.RoleName.CUSTOMER + " role not found"));
        User user = userMapper.toModel(registerUserRequestDto);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(role);

        return userMapper.toDto(userRepository.save(user));
    }

    @Override
    public UserDetailedDto updateUserRole(UpdateUserRoleRequestDto updateUserRoleRequestDto,
                                          Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "User with id: " + userId + " not found"));
        Role role = roleRepository.findByName(updateUserRoleRequestDto.getRole())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Not found role: " + updateUserRoleRequestDto.getRole()));
        user.setRole(role);
        return userMapper.toDetailedDto(userRepository.save(user));
    }

    @Override
    public UserDto getUserInfo(Authentication authentication) {
        Long userId = userUtil.getUserOrThrow(authentication)
                .getId();
        return userMapper.toDto(userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "User with id: " + userId + " not found")));
    }

    @Override
    public UserDto updateUserInfo(Authentication authentication,
                                  UpdateUserInfoRequestDto requestDto) {
        Long userId = userUtil.getUserOrThrow(authentication)
                .getId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "User with id: " + userId + " not found"));
        userMapper.updateUser(requestDto, user);
        if (requestDto.getPassword() != null && !requestDto.getPassword()
                .isEmpty()) {
            user.setPassword(passwordEncoder.encode(requestDto.getPassword()));
        }
        return userMapper.toDto(userRepository.save(user));
    }
}

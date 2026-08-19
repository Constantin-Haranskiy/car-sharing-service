package com.car.service.core.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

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
import com.car.service.core.service.impl.UserServiceImpl;
import com.car.service.core.util.UserDataFactory;
import com.car.service.core.util.UserUtil;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    private static final Long USER_ID = 1L;
    private static final String NOT_FOUND_USER_EXCEPTION_MESSAGE =
            "User with id: %d not found";
    private static final String ENTITY_ALREADY_EXISTS_EXCEPTION_MESSAGE =
            "User with email: %s already exists";
    private static final String ROLE_NOT_FOUND_ON_REGISTER_MESSAGE = "%s role not found";
    private static final String ROLE_NOT_FOUND_ON_UPDATE_MESSAGE = "Not found role: %s";

    private User defaultUser;
    private UserDto defaultUserDto;
    private UserDetailedDto defaultDetailedDto;
    private UpdateUserInfoRequestDto defaultUpdateInfoRequestDto;
    private UpdateUserRoleRequestDto defaultUpdateRoleRequestDto;
    private RegisterUserRequestDto registerUserDto;

    @InjectMocks
    private UserServiceImpl userService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserMapper userMapper;

    @Mock
    private UserUtil userUtil;

    @Mock
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        defaultUser = UserDataFactory.defaultUser();
        defaultUserDto = UserDataFactory.toDto(defaultUser);
        defaultDetailedDto = UserDataFactory.toDetailedDto(defaultUser);
        defaultUpdateInfoRequestDto = UserDataFactory.toUpdateInfoRequestDto(defaultUser);
        defaultUpdateRoleRequestDto = UserDataFactory.toUpdateRoleRequestDto(defaultUser);
        registerUserDto = UserDataFactory.toRegisterRequestDto(defaultUser);
    }

    @Test
    @DisplayName("Verify register() method works")
    public void register_WithValidRequestDto_ReturnsUserDto() throws RegistrationException {
        // GIVEN
        when(userRepository.existsByEmail(registerUserDto.getEmail())).thenReturn(false);
        when(roleRepository.findByName(Role.RoleName.CUSTOMER))
                .thenReturn(Optional.ofNullable(defaultUser.getRole()));
        when(userMapper.toModel(registerUserDto)).thenReturn(defaultUser);
        when(passwordEncoder.encode(any())).thenReturn(UserDataFactory.USER_ENCODED_PASSWORD);
        when(userRepository.save(defaultUser)).thenReturn(defaultUser);
        when(userMapper.toDto(defaultUser)).thenReturn(defaultUserDto);

        // WHEN
        UserDto savedUser = userService.register(registerUserDto);

        // THEN
        assertEquals(defaultUserDto, savedUser);
        verify(userRepository, times(1)).existsByEmail(registerUserDto.getEmail());
        verify(roleRepository, times(1)).findByName(Role.RoleName.CUSTOMER);
        verify(userMapper, times(1)).toModel(registerUserDto);
        verify(passwordEncoder, times(1)).encode(any());
        verify(userRepository, times(1)).save(defaultUser);
        verify(userMapper, times(1)).toDto(defaultUser);
        verifyNoMoreInteractions(userRepository, roleRepository, userMapper, passwordEncoder);
    }

    @Test
    @DisplayName("Verify register() method throws exception when email already exists")
    public void register_WithExistingEmail_ThrowsRegistrationException() {
        // GIVEN
        when(userRepository.existsByEmail(registerUserDto.getEmail())).thenReturn(true);

        // WHEN
        Exception exception = assertThrows(RegistrationException.class,
                () -> userService.register(registerUserDto));

        // THEN
        String actualMessage = exception.getMessage();
        String expectedMessage =
                String.format(ENTITY_ALREADY_EXISTS_EXCEPTION_MESSAGE, registerUserDto.getEmail());
        assertEquals(expectedMessage, actualMessage);

        verify(userRepository, times(1)).existsByEmail(registerUserDto.getEmail());
        verifyNoMoreInteractions(userRepository, roleRepository, userMapper, passwordEncoder);
    }

    @Test
    @DisplayName("Verify register() method throws exception when CUSTOMER role not found")
    public void register_WithMissingCustomerRole_ThrowsEntityNotFoundException() {
        // GIVEN
        when(userRepository.existsByEmail(registerUserDto.getEmail())).thenReturn(false);
        when(roleRepository.findByName(Role.RoleName.CUSTOMER)).thenReturn(Optional.empty());

        // WHEN
        Exception exception = assertThrows(EntityNotFoundException.class,
                () -> userService.register(registerUserDto));

        // THEN
        String actualMessage = exception.getMessage();
        String expectedMessage =
                String.format(ROLE_NOT_FOUND_ON_REGISTER_MESSAGE, Role.RoleName.CUSTOMER);
        assertEquals(expectedMessage, actualMessage);

        verify(userRepository, times(1)).existsByEmail(registerUserDto.getEmail());
        verify(roleRepository, times(1)).findByName(Role.RoleName.CUSTOMER);
        verifyNoMoreInteractions(userRepository, roleRepository, userMapper, passwordEncoder);
    }

    @Test
    @DisplayName("Verify updateUserRole() method works")
    public void updateUserRole_WithValidRequestDtoAndUserId_ReturnsUserDetailedDto() {
        // GIVEN
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(defaultUser));
        when(roleRepository.findByName(defaultUpdateRoleRequestDto.getRole()))
                .thenReturn(Optional.of(defaultUser.getRole()));
        when(userRepository.save(defaultUser)).thenReturn(defaultUser);
        when(userMapper.toDetailedDto(defaultUser)).thenReturn(defaultDetailedDto);

        // WHEN
        UserDetailedDto updatedUser =
                userService.updateUserRole(defaultUpdateRoleRequestDto, USER_ID);

        // THEN
        assertEquals(defaultDetailedDto, updatedUser);
        verify(userRepository, times(1)).findById(USER_ID);
        verify(roleRepository, times(1)).findByName(defaultUpdateRoleRequestDto.getRole());
        verify(userRepository, times(1)).save(defaultUser);
        verify(userMapper, times(1)).toDetailedDto(defaultUser);
        verifyNoMoreInteractions(userRepository, roleRepository, userMapper);
    }

    @Test
    @DisplayName("Verify updateUserRole() method throws exception when user not found")
    public void updateUserRole_WithNotValidUserId_ThrowsEntityNotFoundException() {
        // GIVEN
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

        // WHEN
        Exception exception = assertThrows(EntityNotFoundException.class,
                () -> userService.updateUserRole(defaultUpdateRoleRequestDto, USER_ID));

        // THEN
        String actualMessage = exception.getMessage();
        String expectedMessage = String.format(NOT_FOUND_USER_EXCEPTION_MESSAGE, USER_ID);
        assertEquals(expectedMessage, actualMessage);

        verify(userRepository, times(1)).findById(USER_ID);
        verifyNoMoreInteractions(userRepository, roleRepository, userMapper);
    }

    @Test
    @DisplayName("Verify updateUserRole() method throws exception when role not found")
    public void updateUserRole_WithNotValidRole_ThrowsEntityNotFoundException() {
        // GIVEN
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(defaultUser));
        when(roleRepository.findByName(defaultUpdateRoleRequestDto.getRole()))
                .thenReturn(Optional.empty());

        // WHEN
        Exception exception = assertThrows(EntityNotFoundException.class,
                () -> userService.updateUserRole(defaultUpdateRoleRequestDto, USER_ID));

        // THEN
        String actualMessage = exception.getMessage();
        String expectedMessage = String.format(ROLE_NOT_FOUND_ON_UPDATE_MESSAGE,
                defaultUpdateRoleRequestDto.getRole());
        assertEquals(expectedMessage, actualMessage);

        verify(userRepository, times(1)).findById(USER_ID);
        verify(roleRepository, times(1)).findByName(defaultUpdateRoleRequestDto.getRole());
        verifyNoMoreInteractions(userRepository, roleRepository, userMapper);
    }

    @Test
    @DisplayName("Verify getUserInfo() method works")
    public void getUserInfo_WithValidAuthentication_ReturnsUserDto() {
        // GIVEN
        when(userUtil.getUserOrThrow(authentication)).thenReturn(defaultUser);
        when(userRepository.findById(defaultUser.getId())).thenReturn(Optional.of(defaultUser));
        when(userMapper.toDto(defaultUser)).thenReturn(defaultUserDto);

        // WHEN
        UserDto actualUser = userService.getUserInfo(authentication);

        // THEN
        assertEquals(defaultUserDto, actualUser);
        verify(userUtil, times(1)).getUserOrThrow(authentication);
        verify(userRepository, times(1)).findById(defaultUser.getId());
        verify(userMapper, times(1)).toDto(defaultUser);
        verifyNoMoreInteractions(userUtil, userRepository, userMapper);
    }

    @Test
    @DisplayName("Verify getUserInfo() method throws exception when user not found")
    public void getUserInfo_WithNotValidUserId_ThrowsEntityNotFoundException() {
        // GIVEN
        when(userUtil.getUserOrThrow(authentication)).thenReturn(defaultUser);
        when(userRepository.findById(defaultUser.getId())).thenReturn(Optional.empty());

        // WHEN
        Exception exception = assertThrows(EntityNotFoundException.class,
                () -> userService.getUserInfo(authentication));

        // THEN
        String actualMessage = exception.getMessage();
        String expectedMessage =
                String.format(NOT_FOUND_USER_EXCEPTION_MESSAGE, defaultUser.getId());
        assertEquals(expectedMessage, actualMessage);

        verify(userUtil, times(1)).getUserOrThrow(authentication);
        verify(userRepository, times(1)).findById(defaultUser.getId());
        verifyNoMoreInteractions(userUtil, userRepository, userMapper);
    }

    @Test
    @DisplayName("Verify updateUserInfo() method works without password change")
    public void updateUserInfo_WithValidRequestDtoAndNoPassword_ReturnsUserDto() {
        // GIVEN
        defaultUpdateInfoRequestDto.setPassword(null);

        when(userUtil.getUserOrThrow(authentication)).thenReturn(defaultUser);
        when(userRepository.findById(defaultUser.getId())).thenReturn(Optional.of(defaultUser));
        doNothing().when(userMapper).updateUser(defaultUpdateInfoRequestDto, defaultUser);
        when(userRepository.save(defaultUser)).thenReturn(defaultUser);
        when(userMapper.toDto(defaultUser)).thenReturn(defaultUserDto);

        // WHEN
        UserDto updatedUser =
                userService.updateUserInfo(authentication, defaultUpdateInfoRequestDto);

        // THEN
        assertEquals(defaultUserDto, updatedUser);
        verify(userUtil, times(1)).getUserOrThrow(authentication);
        verify(userRepository, times(1)).findById(defaultUser.getId());
        verify(userMapper, times(1)).updateUser(defaultUpdateInfoRequestDto, defaultUser);
        verify(userRepository, times(1)).save(defaultUser);
        verify(userMapper, times(1)).toDto(defaultUser);
        verifyNoMoreInteractions(userUtil, userRepository, userMapper, passwordEncoder);
    }

    @Test
    @DisplayName("Verify updateUserInfo() method encodes password when new password is provided")
    public void updateUserInfo_WithNewPassword_EncodesPasswordAndReturnsUserDto() {
        // GIVEN
        defaultUpdateInfoRequestDto.setPassword("newPassword");

        when(userUtil.getUserOrThrow(authentication)).thenReturn(defaultUser);
        when(userRepository.findById(defaultUser.getId())).thenReturn(Optional.of(defaultUser));
        doNothing().when(userMapper).updateUser(defaultUpdateInfoRequestDto, defaultUser);
        when(passwordEncoder.encode(defaultUpdateInfoRequestDto.getPassword()))
                .thenReturn("encodedNewPassword");
        when(userRepository.save(defaultUser)).thenReturn(defaultUser);
        when(userMapper.toDto(defaultUser)).thenReturn(defaultUserDto);

        // WHEN
        UserDto updatedUser =
                userService.updateUserInfo(authentication, defaultUpdateInfoRequestDto);

        // THEN
        assertEquals(defaultUserDto, updatedUser);
        verify(userUtil, times(1)).getUserOrThrow(authentication);
        verify(userRepository, times(1)).findById(defaultUser.getId());
        verify(userMapper, times(1)).updateUser(defaultUpdateInfoRequestDto, defaultUser);
        verify(passwordEncoder, times(1)).encode(defaultUpdateInfoRequestDto.getPassword());
        verify(userRepository, times(1)).save(defaultUser);
        verify(userMapper, times(1)).toDto(defaultUser);
        verifyNoMoreInteractions(userUtil, userRepository, userMapper, passwordEncoder);
    }

    @Test
    @DisplayName("Verify updateUserInfo() method throws exception when user not found")
    public void updateUserInfo_WithNotValidUserId_ThrowsEntityNotFoundException() {
        // GIVEN
        when(userUtil.getUserOrThrow(authentication)).thenReturn(defaultUser);
        when(userRepository.findById(defaultUser.getId())).thenReturn(Optional.empty());

        // WHEN
        Exception exception = assertThrows(EntityNotFoundException.class,
                () -> userService.updateUserInfo(authentication, defaultUpdateInfoRequestDto));

        // THEN
        String actualMessage = exception.getMessage();
        String expectedMessage =
                String.format(NOT_FOUND_USER_EXCEPTION_MESSAGE, defaultUser.getId());
        assertEquals(expectedMessage, actualMessage);

        verify(userUtil, times(1)).getUserOrThrow(authentication);
        verify(userRepository, times(1)).findById(defaultUser.getId());
        verifyNoMoreInteractions(userUtil, userRepository, userMapper, passwordEncoder);
    }
}
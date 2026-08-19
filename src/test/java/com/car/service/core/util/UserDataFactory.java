package com.car.service.core.util;

import com.car.service.core.dto.LoginUserRequestDto;
import com.car.service.core.dto.LoginUserResponseDto;
import com.car.service.core.dto.RegisterUserRequestDto;
import com.car.service.core.dto.UpdateUserInfoRequestDto;
import com.car.service.core.dto.UpdateUserRoleRequestDto;
import com.car.service.core.dto.UserDetailedDto;
import com.car.service.core.dto.UserDto;
import com.car.service.core.model.Role;
import com.car.service.core.model.User;
import java.math.BigDecimal;

public class UserDataFactory {
    public static final long USER_ID = 2L;
    public static final long CUSTOMER_ROLE_ID = 1L;
    public static final String USER_EMAIL = "user@example.com";
    public static final String USER_DECODED_PASSWORD = "Qwer12343";
    public static final String USER_ENCODED_PASSWORD =
            "$2a$10$gZWbrieHoO5KA90biNPShO.VxhwYgqOn74o3rDB0zYh4m2KohQCqC";
    public static final String USERS_ME_URI = "/users/me";
    public static final String USERS_UPDATE_URI_TEMPLATE = "/users/%d/role";
    public static final String REGISTER_URI = "/auth/register";
    public static final String LOGIN_URI = "/auth/login";

    public static User defaultUser() {
        Role customerRole = new Role();
        customerRole.setId(CUSTOMER_ROLE_ID);
        customerRole.setName(Role.RoleName.CUSTOMER);

        User user = new User();
        user.setId(USER_ID);
        user.setEmail(USER_EMAIL);
        user.setFirstName("FirstName");
        user.setLastName("LastName");
        user.setPassword(USER_ENCODED_PASSWORD);
        user.setRole(customerRole);
        return user;
    }

    public static UserDto toDto(User user) {
        UserDto userDto = new UserDto();
        userDto.setId(user.getId());
        userDto.setEmail(user.getEmail());
        userDto.setFirstName(user.getFirstName());
        userDto.setLastName(user.getLastName());
        return userDto;
    }

    public static UserDetailedDto toDetailedDto(User user) {
        UserDetailedDto userDto = new UserDetailedDto();
        userDto.setId(user.getId());
        userDto.setEmail(user.getEmail());
        userDto.setFirstName(user.getFirstName());
        userDto.setLastName(user.getLastName());
        userDto.setRole(Role.RoleName.CUSTOMER);
        return userDto;
    }

    public static RegisterUserRequestDto toRegisterRequestDto(User user) {
        RegisterUserRequestDto requestDto = new RegisterUserRequestDto();
        requestDto.setEmail(user.getEmail());
        requestDto.setFirstName(user.getFirstName());
        requestDto.setLastName(user.getLastName());
        requestDto.setPassword(USER_DECODED_PASSWORD);
        requestDto.setRepeatPassword(USER_DECODED_PASSWORD);
        return requestDto;
    }

    public static LoginUserRequestDto toLoginRequestDto(User user) {
        LoginUserRequestDto requestDto = new LoginUserRequestDto();
        requestDto.setEmail(user.getEmail());
        requestDto.setPassword(USER_DECODED_PASSWORD);
        return requestDto;
    }

    public static UpdateUserInfoRequestDto toUpdateInfoRequestDto(User user) {
        UpdateUserInfoRequestDto requestDto = new UpdateUserInfoRequestDto();
        requestDto.setEmail(user.getEmail());
        requestDto.setFirstName(user.getFirstName());
        requestDto.setLastName(user.getLastName());
        requestDto.setPassword(USER_DECODED_PASSWORD);
        requestDto.setRepeatPassword(USER_DECODED_PASSWORD);
        return requestDto;
    }

    public static UpdateUserRoleRequestDto toUpdateRoleRequestDto(User user) {
        UpdateUserRoleRequestDto requestDto = new UpdateUserRoleRequestDto();
        requestDto.setRole(Role.RoleName.CUSTOMER);
        return requestDto;
    }
}
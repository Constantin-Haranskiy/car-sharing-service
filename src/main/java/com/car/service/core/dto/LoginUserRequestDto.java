package com.car.service.core.dto;

import com.car.service.core.validation.Password;
import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginUserRequestDto {
    @Email
    private String email;
    @Password
    private String password;
}

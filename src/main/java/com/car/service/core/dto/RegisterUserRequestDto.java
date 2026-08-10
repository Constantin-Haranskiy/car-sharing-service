package com.car.service.core.dto;

import com.car.service.core.validation.FieldMatch;
import com.car.service.core.validation.Password;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@FieldMatch(expected = "password", actual = "repeatPassword")
public class RegisterUserRequestDto {
    @NotBlank
    @Email
    private String email;
    @NotBlank
    private String firstName;
    @NotBlank
    private String lastName;
    @Password
    private String password;
    @Password
    private String repeatPassword;
}

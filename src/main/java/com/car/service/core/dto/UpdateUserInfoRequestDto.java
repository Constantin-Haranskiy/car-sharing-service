package com.car.service.core.dto;

import com.car.service.core.validation.FieldMatch;
import com.car.service.core.validation.NotBlankOrNull;
import com.car.service.core.validation.Password;
import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@FieldMatch(expected = "password", actual = "repeatPassword")
public class UpdateUserInfoRequestDto {
    @Email
    private String email;
    @NotBlankOrNull
    private String firstName;
    @NotBlankOrNull
    private String lastName;

    @Password(nullable = true)
    private String password;

    @Password(nullable = true)
    private String repeatPassword;
}

package com.car.service.core.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

public class PasswordValidator implements ConstraintValidator<Password, String> {
    private static final String PASSWORD_PATTERN =
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[a-zA-Z\\d]{8,}$";

    private boolean nullable;

    @Override
    public void initialize(Password password) {
        nullable = password.nullable();
    }

    @Override
    public boolean isValid(String password, ConstraintValidatorContext constraintValidatorContext) {
        return password == null && nullable || password != null && Pattern
                .compile(PASSWORD_PATTERN)
                .matcher(password)
                .matches();
    }
}

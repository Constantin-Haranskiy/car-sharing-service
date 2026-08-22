package com.car.service.core.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

public class NotBlankOrNullValidator implements ConstraintValidator<NotBlankOrNull, String> {
    private static final String FIELD_PATTERN = ".*\\S.*";

    @Override
    public boolean isValid(String field, ConstraintValidatorContext constraintValidatorContext) {
        return field == null || Pattern
                .compile(FIELD_PATTERN)
                .matcher(field)
                .matches();
    }
}

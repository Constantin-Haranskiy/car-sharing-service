package com.car.service.core.util;

import com.car.service.core.exception.AuthorizationException;
import com.car.service.core.exception.ExceptionMessages;
import com.car.service.core.model.User;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class UserUtil {
    public User getUserOrThrow(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            return ((User) (authentication.getPrincipal()));
        }

        throw new AuthorizationException(ExceptionMessages.USER_NOT_AUTHENTICATED);
    }
}

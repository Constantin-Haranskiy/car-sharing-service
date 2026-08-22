package com.car.service.core.util;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

public class ServletUtil {
    public static String getBaseUri() {
        return ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .replacePath(null)
                .build()
                .toUriString();
    }
}

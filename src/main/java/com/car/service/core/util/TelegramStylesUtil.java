package com.car.service.core.util;

import org.springframework.stereotype.Component;

@Component
public class TelegramStylesUtil {
    private static final String ITALIC_HTML_TEMPLATE = "<i>%s</i>";
    private static final String QUOTE_HTML_TEMPLATE = "<blockquote>%s</blockquote>";

    public static String quote(String text) {
        return QUOTE_HTML_TEMPLATE.formatted(text);
    }

    public static String italic(String text) {
        return ITALIC_HTML_TEMPLATE.formatted(text);
    }
}

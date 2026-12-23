package com.api.config;

import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

/** Lấy message theo ngôn ngữ của request (header Accept-Language). */
@Component
public class Messages {
    private final MessageSource source;

    public Messages(MessageSource source) { this.source = source; }

    public String get(String key, Object... args) {
        Locale locale = LocaleContextHolder.getLocale();
        return source.getMessage(key, args, key, locale); // không có key thì trả lại chính key
    }
}

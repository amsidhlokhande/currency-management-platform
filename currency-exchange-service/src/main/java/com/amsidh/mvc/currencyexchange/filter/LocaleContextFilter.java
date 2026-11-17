package com.amsidh.mvc.currencyexchange.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Locale;
import java.util.Set;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class LocaleContextFilter extends OncePerRequestFilter {

    private static final Set<String> SUPPORTED_LANGUAGES = Set.of("en", "hi", "mr");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String acceptLanguage = request.getHeader("Accept-Language");
        Locale resolvedLocale = Locale.ENGLISH;

        if (acceptLanguage != null && !acceptLanguage.isBlank()) {
            String lang = acceptLanguage.split("[,;_-]")[0].trim().toLowerCase();
            if (SUPPORTED_LANGUAGES.contains(lang)) {
                resolvedLocale = Locale.forLanguageTag(lang);
            }
        }

        LocaleContextHolder.setLocale(resolvedLocale);

        try {
            filterChain.doFilter(request, response);
        } finally {
            LocaleContextHolder.resetLocaleContext();
        }
    }
}

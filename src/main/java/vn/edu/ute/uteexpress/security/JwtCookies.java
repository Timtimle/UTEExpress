package vn.edu.ute.uteexpress.security;

import vn.edu.ute.uteexpress.config.AppProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

/** Đọc JWT từ request và tạo cookie HttpOnly chứa JWT (JavaScript không đọc được). */
@Component
public class JwtCookies {

    private static final String BEARER = "Bearer ";

    private final AppProperties.Jwt settings;

    public JwtCookies(AppProperties properties) {
        this.settings = properties.getJwt();
    }

    public ResponseCookie create(String token, Duration maxAge) {
        return base(token).maxAge(maxAge).build();
    }

    public ResponseCookie clear() {
        return base("").maxAge(0).build();
    }

    private ResponseCookie.ResponseCookieBuilder base(String value) {
        return ResponseCookie.from(settings.getCookieName(), value)
                .httpOnly(true)
                .secure(settings.isCookieSecure())
                .sameSite("Lax")
                .path("/");
    }

    /** Ưu tiên header Authorization (REST API), sau đó tới cookie (trang JSP). */
    public String resolveToken(HttpServletRequest request) {
        String bearer = bearerToken(request);
        if (bearer != null) {
            return bearer;
        }
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if (settings.getCookieName().equals(cookie.getName()) && !cookie.getValue().isBlank()) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    public static String bearerToken(HttpServletRequest request) {
        return bearerToken(request.getHeader(HttpHeaders.AUTHORIZATION));
    }

    public static String bearerToken(String header) {
        return header != null && header.startsWith(BEARER) ? header.substring(BEARER.length()).trim() : null;
    }
}

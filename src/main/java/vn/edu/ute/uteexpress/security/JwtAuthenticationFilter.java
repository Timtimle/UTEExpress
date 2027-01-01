package vn.edu.ute.uteexpress.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Chạy một lần cho mỗi request: có JWT hợp lệ thì gắn người dùng vào SecurityContext.
 * Không khai báo @Component để Spring Boot không đăng ký filter này thêm lần nữa ngoài chuỗi bảo mật.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtAuthenticator authenticator;
    private final JwtCookies cookies;

    public JwtAuthenticationFilter(JwtAuthenticator authenticator, JwtCookies cookies) {
        this.authenticator = authenticator;
        this.cookies = cookies;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String token = cookies.resolveToken(request);
        if (token != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            authenticator.authenticate(token).ifPresent(authentication -> {
                SecurityContext context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(authentication);
                SecurityContextHolder.setContext(context);
            });
        }
        chain.doFilter(request, response);
    }

    /** Tệp tĩnh không cần biết người dùng là ai, bỏ qua để đỡ truy vấn CSDL. */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.startsWith("/css/") || path.startsWith("/js/") || path.startsWith("/img/")
                || path.startsWith("/fonts/") || path.startsWith("/webjars/");
    }
}

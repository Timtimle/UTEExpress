package vn.edu.ute.uteexpress.config;

import vn.edu.ute.uteexpress.security.JwtAuthenticationFilter;
import vn.edu.ute.uteexpress.security.JwtAuthenticator;
import vn.edu.ute.uteexpress.security.JwtCookies;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.session.NullAuthenticatedSessionStrategy;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Configuration
public class SecurityConfig {

    private static final String[] PUBLIC_PATHS = {
            "/", "/tracking", "/pricing", "/branches",
            "/login", "/register", "/verify-otp", "/resend-otp", "/forgot-password", "/reset-password",
            "/css/**", "/js/**", "/img/**", "/fonts/**", "/webjars/**", "/uploads/avatars/**", "/favicon.ico",
            "/ws/**", "/error", "/api/v1/auth/**", "/api/v1/public/**"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticator authenticator,
                                                   JwtCookies cookies) throws Exception {
        http
                // Trạng thái đăng nhập nằm hoàn toàn trong JWT, không dùng session
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .requestCache(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                // JWT nằm trong cookie nên form vẫn cần CSRF. Request mang header Bearer thì không cần.
                .csrf(csrf -> csrf
                        .csrfTokenRepository(new CookieCsrfTokenRepository())
                        // JWT được xác thực lại ở mỗi request; mặc định Spring coi đó là đăng nhập mới và xóa cookie CSRF
                        .sessionAuthenticationStrategy(new NullAuthenticatedSessionStrategy())
                        .ignoringRequestMatchers("/ws/**", "/api/v1/auth/**", "/api/v1/public/**")
                        .ignoringRequestMatchers(request -> JwtCookies.bearerToken(request) != null))
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .authorizeHttpRequests(auth -> auth
                        // JSP được mở bằng FORWARD, trang lỗi bằng ERROR
                        .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.INCLUDE, DispatcherType.ERROR).permitAll()
                        .requestMatchers(PUBLIC_PATHS).permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/manager/**").hasRole("MANAGER")
                        .requestMatchers("/shipper/**", "/api/v1/shipper/**").hasRole("SHIPPER")
                        .requestMatchers("/customer/**").hasRole("CUSTOMER")
                        .anyRequest().authenticated())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, e) -> onUnauthenticated(request, response))
                        .accessDeniedHandler((request, response, e) -> onDenied(request, response)))
                .addFilterBefore(new JwtAuthenticationFilter(authenticator, cookies), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    private static void onUnauthenticated(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (isApi(request)) {
            writeJson(response, HttpServletResponse.SC_UNAUTHORIZED, "Bạn chưa đăng nhập hoặc phiên đã hết hạn");
            return;
        }
        String target = request.getContextPath() + "/login";
        if ("GET".equals(request.getMethod())) {
            String path = request.getRequestURI().substring(request.getContextPath().length());
            target += "?next=" + URLEncoder.encode(path, StandardCharsets.UTF_8);
        }
        response.sendRedirect(target);
    }

    private static void onDenied(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (isApi(request)) {
            writeJson(response, HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền thực hiện thao tác này");
            return;
        }
        response.sendError(HttpServletResponse.SC_FORBIDDEN);
    }

    private static boolean isApi(HttpServletRequest request) {
        return request.getRequestURI().startsWith(request.getContextPath() + "/api/");
    }

    private static void writeJson(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"message\":\"" + message + "\"}");
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public static PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

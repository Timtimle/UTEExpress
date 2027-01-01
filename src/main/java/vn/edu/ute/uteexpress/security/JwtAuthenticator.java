package vn.edu.ute.uteexpress.security;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Đổi chuỗi JWT thành Authentication. Dùng chung cho HTTP và WebSocket. */
@Component
public class JwtAuthenticator {

    private final JwtService jwtService;
    private final UserPrincipalService userPrincipalService;

    public JwtAuthenticator(JwtService jwtService, UserPrincipalService userPrincipalService) {
        this.jwtService = jwtService;
        this.userPrincipalService = userPrincipalService;
    }

    public Optional<Authentication> authenticate(String token) {
        return jwtService.parse(token).flatMap(info -> {
            try {
                UserPrincipal user = userPrincipalService.loadUserByUsername(info.username());
                boolean valid = user.isEnabled() && user.isAccountNonLocked()
                        && user.getTokenVersion() == info.version();
                if (!valid) {
                    return Optional.empty();
                }
                return Optional.of(new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
            } catch (UsernameNotFoundException ex) {
                return Optional.empty();
            }
        });
    }
}

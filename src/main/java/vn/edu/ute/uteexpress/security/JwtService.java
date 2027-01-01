package vn.edu.ute.uteexpress.security;

import vn.edu.ute.uteexpress.config.AppProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

/** Tạo và kiểm tra JWT ký bằng HMAC-SHA256. */
@Service
public class JwtService {

    private static final String CLAIM_ROLE = "role";
    private static final String CLAIM_VERSION = "ver";

    private final SecretKey key;
    private final Duration lifetime;

    public JwtService(AppProperties properties) {
        // Khóa ngắn hơn 32 byte sẽ bị từ chối ngay khi khởi động
        this.key = Keys.hmacShaKeyFor(properties.getJwt().getSecret().getBytes(StandardCharsets.UTF_8));
        this.lifetime = Duration.ofMinutes(properties.getJwt().getExpirationMinutes());
    }

    public String generate(UserPrincipal user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(user.getUsername())
                .claim(CLAIM_ROLE, user.getRole().name())
                .claim(CLAIM_VERSION, user.getTokenVersion())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(lifetime)))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    /** Trả về rỗng nếu token sai chữ ký, hết hạn hoặc không đúng định dạng. */
    public Optional<TokenInfo> parse(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
            Integer version = claims.get(CLAIM_VERSION, Integer.class);
            return Optional.of(new TokenInfo(claims.getSubject(), version == null ? -1 : version));
        } catch (JwtException | IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    public Duration getLifetime() {
        return lifetime;
    }

    public record TokenInfo(String username, int version) {
    }
}

package vn.edu.ute.uteexpress.security;

import vn.edu.ute.uteexpress.config.AppProperties;
import vn.edu.ute.uteexpress.entity.User;
import vn.edu.ute.uteexpress.enums.Role;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private static JwtService service(String secret, long minutes) {
        AppProperties properties = new AppProperties();
        properties.getJwt().setSecret(secret);
        properties.getJwt().setExpirationMinutes(minutes);
        return new JwtService(properties);
    }

    private static UserPrincipal user() {
        User user = new User();
        user.setUsername("khach1");
        user.setFullName("Nguyễn Mộc Lan");
        user.setRole(Role.CUSTOMER);
        user.setTokenVersion(3);
        return new UserPrincipal(user);
    }

    private static final String SECRET = "day-la-khoa-kiem-thu-dai-hon-32-ky-tu";

    @Test
    void tokenCarriesUsernameAndVersion() {
        JwtService jwt = service(SECRET, 5);
        JwtService.TokenInfo info = jwt.parse(jwt.generate(user())).orElseThrow();
        assertEquals("khach1", info.username());
        assertEquals(3, info.version());
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() {
        String token = service("mot-khoa-khac-cung-dai-hon-32-ky-tu-nhe", 5).generate(user());
        assertTrue(service(SECRET, 5).parse(token).isEmpty());
    }

    @Test
    void expiredOrMalformedTokenIsRejected() {
        JwtService jwt = service(SECRET, -1);
        assertTrue(jwt.parse(jwt.generate(user())).isEmpty());
        assertTrue(jwt.parse("khong-phai-jwt").isEmpty());
    }
}

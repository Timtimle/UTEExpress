package vn.edu.ute.uteexpress.security;

import vn.edu.ute.uteexpress.entity.Branch;
import vn.edu.ute.uteexpress.entity.User;
import vn.edu.ute.uteexpress.enums.Role;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StompSecurityInterceptorTest {

    private final StompSecurityInterceptor interceptor = new StompSecurityInterceptor(null, null);

    private static UserPrincipal user(Role role, Long branchId) {
        User user = new User();
        user.setUsername("u");
        user.setFullName("U");
        user.setRole(role);
        if (branchId != null) {
            Branch branch = new Branch();
            branch.setId(branchId);
            user.setBranch(branch);
        }
        return new UserPrincipal(user);
    }

    @Test
    void guestsOnlyHearPublicTracking() {
        assertTrue(interceptor.canSubscribe(null, "/topic/tracking.UTE261230ABCDE"));
        assertFalse(interceptor.canSubscribe(null, "/user/queue/notifications"));
        assertFalse(interceptor.canSubscribe(null, "/topic/branch.1"));
        assertFalse(interceptor.canSend(null, "/app/chat/1"));
    }

    @Test
    void managersHearOnlyTheirBranch() {
        UserPrincipal manager = user(Role.MANAGER, 7L);
        assertTrue(interceptor.canSubscribe(manager, "/topic/branch.7"));
        assertFalse(interceptor.canSubscribe(manager, "/topic/branch.8"));
    }

    @Test
    void wildcardsAndDirectBroadcastsAreBlocked() {
        UserPrincipal admin = user(Role.ADMIN, null);
        assertFalse(interceptor.canSubscribe(admin, "/topic/**"));
        assertFalse(interceptor.canSubscribe(admin, "/topic/tracking.*"));
        assertFalse(interceptor.canSend(admin, "/topic/branch.1"));
        assertTrue(interceptor.canSend(admin, "/app/chat/12"));
    }
}

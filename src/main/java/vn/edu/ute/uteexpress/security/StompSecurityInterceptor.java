package vn.edu.ute.uteexpress.security;

import vn.edu.ute.uteexpress.enums.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Kiểm soát kênh WebSocket: ai được nghe kênh nào, được gửi tới đâu.
 * Chỉ các kênh trong danh sách dưới đây được chấp nhận, mọi kênh khác (kể cả ký tự đại diện) bị bỏ qua.
 */
@Component
public class StompSecurityInterceptor implements ChannelInterceptor {

    private static final Logger log = LoggerFactory.getLogger(StompSecurityInterceptor.class);

    private static final String USER_NOTIFICATIONS = "/user/queue/notifications";
    private static final Pattern TRACKING = Pattern.compile("/topic/tracking\\.[A-Z0-9]{6,20}");
    private static final Pattern BRANCH = Pattern.compile("/topic/branch\\.(\\d{1,18})");
    private static final Pattern CHAT = Pattern.compile("/topic/chat\\.(\\d{1,18})");
    private static final Pattern CHAT_SEND = Pattern.compile("/app/chat/\\d{1,18}");

    private final JwtAuthenticator authenticator;
    private final ShipmentAccess shipmentAccess;

    public StompSecurityInterceptor(JwtAuthenticator authenticator, ShipmentAccess shipmentAccess) {
        this.authenticator = authenticator;
        this.shipmentAccess = shipmentAccess;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }
        UserPrincipal user = principalOf(accessor.getUser());
        StompCommand command = accessor.getCommand();

        if (command == StompCommand.CONNECT) {
            authenticateByHeader(accessor);
        } else if (command == StompCommand.SUBSCRIBE && !canSubscribe(user, accessor.getDestination())) {
            log.warn("Từ chối đăng ký kênh {} của {}", accessor.getDestination(), nameOf(user));
            return null;
        } else if (command == StompCommand.SEND && !canSend(user, accessor.getDestination())) {
            log.warn("Từ chối gửi tin tới {} của {}", accessor.getDestination(), nameOf(user));
            return null;
        }
        return message;
    }

    /**
     * Trình duyệt đã được nhận diện qua cookie khi bắt tay HTTP. Ứng dụng di động
     * không có cookie thì gửi header "Authorization: Bearer ..." trong khung CONNECT.
     */
    private void authenticateByHeader(StompHeaderAccessor accessor) {
        String token = JwtCookies.bearerToken(accessor.getFirstNativeHeader(HttpHeaders.AUTHORIZATION));
        if (token != null) {
            authenticator.authenticate(token).ifPresent(accessor::setUser);
        }
    }

    boolean canSubscribe(UserPrincipal user, String destination) {
        if (destination == null) {
            return false;
        }
        if (TRACKING.matcher(destination).matches()) {
            return true;
        }
        if (user == null) {
            return false;
        }
        if (USER_NOTIFICATIONS.equals(destination)) {
            return true;
        }
        Matcher branch = BRANCH.matcher(destination);
        if (branch.matches()) {
            return user.hasRole(Role.ADMIN)
                    || user.hasRole(Role.MANAGER) && Long.valueOf(branch.group(1)).equals(user.getBranchId());
        }
        Matcher chat = CHAT.matcher(destination);
        return chat.matches() && shipmentAccess.canView(user, Long.valueOf(chat.group(1)));
    }

    /** Client chỉ được gửi vào /app/chat/{id}; quyền trên vận đơn được ChatService kiểm tra tiếp. */
    boolean canSend(UserPrincipal user, String destination) {
        return user != null && destination != null && CHAT_SEND.matcher(destination).matches();
    }

    private static UserPrincipal principalOf(Principal principal) {
        return principal instanceof Authentication auth && auth.getPrincipal() instanceof UserPrincipal user ? user : null;
    }

    private static String nameOf(UserPrincipal user) {
        return user == null ? "khách" : user.getUsername();
    }
}

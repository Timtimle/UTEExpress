package vn.edu.ute.uteexpress.web;

import vn.edu.ute.uteexpress.exception.BusinessException;
import vn.edu.ute.uteexpress.exception.NotFoundException;
import vn.edu.ute.uteexpress.security.UserPrincipal;
import vn.edu.ute.uteexpress.service.ChatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import java.security.Principal;

/** Nhận tin nhắn STOMP gửi tới /app/chat/{shipmentId}; ChatService lưu rồi phát lại cho mọi người đang xem. */
@Controller
public class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    public record ChatRequest(String content) {
    }

    @MessageMapping("/chat/{shipmentId}")
    public void send(@DestinationVariable Long shipmentId, @Payload ChatRequest request, Principal principal) {
        UserPrincipal user = (UserPrincipal) ((Authentication) principal).getPrincipal();
        chatService.post(shipmentId, request.content(), user);
    }

    @MessageExceptionHandler({BusinessException.class, NotFoundException.class})
    public void onError(RuntimeException ex) {
        log.debug("Tin nhắn bị từ chối: {}", ex.getMessage());
    }
}

package vn.edu.ute.uteexpress.event;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Đẩy dữ liệu qua WebSocket. Chỉ chạy sau khi giao dịch CSDL đã commit,
 * nên trình duyệt không bao giờ nhận tin về một thay đổi bị rollback.
 */
@Component
public class RealtimeListener {

    private final SimpMessagingTemplate messaging;

    public RealtimeListener(SimpMessagingTemplate messaging) {
        this.messaging = messaging;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onShipmentChanged(ShipmentChangedEvent e) {
        messaging.convertAndSend("/topic/tracking." + e.trackingCode(), e.event());
        for (Long branchId : e.branchIds()) {
            messaging.convertAndSend("/topic/branch." + branchId, e.event());
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onNotification(NotificationCreatedEvent e) {
        messaging.convertAndSendToUser(e.username(), "/queue/notifications", e);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onChat(ChatPostedEvent e) {
        messaging.convertAndSend("/topic/chat." + e.shipmentId(), e.message());
    }
}

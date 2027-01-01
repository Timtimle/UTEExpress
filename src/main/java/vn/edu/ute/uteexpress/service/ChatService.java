package vn.edu.ute.uteexpress.service;

import vn.edu.ute.uteexpress.dto.ChatView;
import vn.edu.ute.uteexpress.entity.ChatMessage;
import vn.edu.ute.uteexpress.entity.Shipment;
import vn.edu.ute.uteexpress.entity.User;
import vn.edu.ute.uteexpress.event.ChatPostedEvent;
import vn.edu.ute.uteexpress.exception.BusinessException;
import vn.edu.ute.uteexpress.repository.ChatMessageRepository;
import vn.edu.ute.uteexpress.repository.UserRepository;
import vn.edu.ute.uteexpress.security.UserPrincipal;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Trao đổi giữa người gửi, shipper và bưu cục về một vận đơn. */
@Service
public class ChatService {

    private static final int MAX_LENGTH = 1000;

    private final ChatMessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ShipmentService shipmentService;
    private final NotificationService notificationService;
    private final ApplicationEventPublisher events;

    public ChatService(ChatMessageRepository messageRepository, UserRepository userRepository,
                       ShipmentService shipmentService, NotificationService notificationService,
                       ApplicationEventPublisher events) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.shipmentService = shipmentService;
        this.notificationService = notificationService;
        this.events = events;
    }

    @Transactional(readOnly = true)
    public List<ChatView> messages(Long shipmentId, UserPrincipal principal) {
        shipmentService.getAccessible(shipmentId, principal);
        return messageRepository.findByShipmentIdOrderByIdAsc(shipmentId).stream().map(ChatView::new).toList();
    }

    @Transactional
    public ChatView post(Long shipmentId, String content, UserPrincipal principal) {
        Shipment shipment = shipmentService.getAccessible(shipmentId, principal);
        if (content == null || content.isBlank()) {
            throw new BusinessException("Tin nhắn đang để trống");
        }
        if (content.length() > MAX_LENGTH) {
            throw new BusinessException("Tin nhắn dài tối đa " + MAX_LENGTH + " ký tự");
        }
        User author = userRepository.findById(principal.getId()).orElseThrow();
        ChatMessage message = new ChatMessage();
        message.setShipment(shipment);
        message.setAuthor(author);
        message.setContent(content.trim());
        messageRepository.save(message);

        ChatView view = new ChatView(message);
        events.publishEvent(new ChatPostedEvent(shipmentId, view));
        notifyOtherSide(shipment, author);
        return view;
    }

    /** Khách nhắn thì báo bưu cục đang phụ trách; nhân viên nhắn thì báo khách. */
    private void notifyOtherSide(Shipment shipment, User author) {
        String title = "Tin nhắn về " + shipment.getTrackingCode();
        String content = author.getFullName() + " vừa gửi một tin nhắn";
        String link = "/shipments/" + shipment.getId();
        if (author.getId().equals(shipment.getSender().getId())) {
            Long branchId = shipment.getCurrentBranch() != null
                    ? shipment.getCurrentBranch().getId() : shipment.getOriginBranch().getId();
            notificationService.notifyManagers(branchId, title, content, link);
        } else {
            notificationService.send(shipment.getSender(), title, content, link);
        }
    }
}

package vn.edu.ute.uteexpress.api;

import vn.edu.ute.uteexpress.api.ApiModels.NotificationInfo;
import vn.edu.ute.uteexpress.api.ApiModels.PageResponse;
import vn.edu.ute.uteexpress.api.ApiModels.ShipmentInfo;
import vn.edu.ute.uteexpress.api.ApiModels.UserInfo;
import vn.edu.ute.uteexpress.dto.ChatView;
import vn.edu.ute.uteexpress.dto.EventView;
import vn.edu.ute.uteexpress.dto.ShipmentFilter;
import vn.edu.ute.uteexpress.dto.ShipmentForm;
import vn.edu.ute.uteexpress.entity.Shipment;
import vn.edu.ute.uteexpress.enums.Role;
import vn.edu.ute.uteexpress.exception.BusinessException;
import vn.edu.ute.uteexpress.repository.ShipmentSpecs;
import vn.edu.ute.uteexpress.security.UserPrincipal;
import vn.edu.ute.uteexpress.service.ChatService;
import vn.edu.ute.uteexpress.service.NotificationService;
import vn.edu.ute.uteexpress.service.ShipmentService;
import vn.edu.ute.uteexpress.service.TrackingService;
import jakarta.validation.Valid;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** API vận đơn và thông báo cho người đã đăng nhập (gửi kèm header Authorization: Bearer). */
@RestController
@RequestMapping("/api/v1")
public class ShipmentApiController {

    private static final int MAX_SIZE = 100;

    private final ShipmentService shipmentService;
    private final TrackingService trackingService;
    private final ChatService chatService;
    private final NotificationService notificationService;

    public ShipmentApiController(ShipmentService shipmentService, TrackingService trackingService,
                                 ChatService chatService, NotificationService notificationService) {
        this.shipmentService = shipmentService;
        this.trackingService = trackingService;
        this.chatService = chatService;
        this.notificationService = notificationService;
    }

    @GetMapping("/me")
    public UserInfo me(@AuthenticationPrincipal UserPrincipal me) {
        return UserInfo.of(me);
    }

    /** Danh sách trong phạm vi của vai trò: khách thấy đơn mình gửi, shipper thấy đơn mình xử lý... */
    @GetMapping("/shipments")
    public PageResponse<ShipmentInfo> list(ShipmentFilter filter, @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "20") int size,
                                           @AuthenticationPrincipal UserPrincipal me) {
        int limit = Math.min(Math.max(size, 1), MAX_SIZE);
        return PageResponse.of(shipmentService.search(scopeOf(me), filter, page, limit), ShipmentInfo::of);
    }

    @GetMapping("/shipments/{id}")
    public ShipmentInfo detail(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal me) {
        return ShipmentInfo.of(shipmentService.getAccessible(id, me));
    }

    @GetMapping("/shipments/{id}/events")
    public List<EventView> events(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal me) {
        shipmentService.getAccessible(id, me);
        return trackingService.history(id).stream().map(EventView::new).toList();
    }

    @GetMapping("/shipments/{id}/messages")
    public List<ChatView> messages(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal me) {
        return chatService.messages(id, me);
    }

    @PostMapping("/shipments")
    public ResponseEntity<ShipmentInfo> create(@Valid @RequestBody ShipmentForm form, @AuthenticationPrincipal UserPrincipal me) {
        if (!me.hasRole(Role.CUSTOMER)) {
            throw new BusinessException("Chỉ tài khoản khách hàng tạo được vận đơn");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(ShipmentInfo.of(shipmentService.create(form, me)));
    }

    @PostMapping("/shipments/{id}/cancel")
    public ShipmentInfo cancel(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal me) {
        shipmentService.cancel(id, me);
        return ShipmentInfo.of(shipmentService.getAccessible(id, me));
    }

    @GetMapping("/notifications")
    public PageResponse<NotificationInfo> notifications(@RequestParam(defaultValue = "0") int page,
                                                        @AuthenticationPrincipal UserPrincipal me) {
        return PageResponse.of(notificationService.list(me.getId(), page, 20), NotificationInfo::of);
    }

    @GetMapping("/notifications/unread-count")
    public Map<String, Long> unreadCount(@AuthenticationPrincipal UserPrincipal me) {
        return Map.of("count", notificationService.countUnseen(me.getId()));
    }

    private static Specification<Shipment> scopeOf(UserPrincipal me) {
        return switch (me.getRole()) {
            case ADMIN -> ShipmentSpecs.all();
            case MANAGER -> ShipmentSpecs.relatedTo(me.getBranchId());
            case SHIPPER -> ShipmentSpecs.handledBy(me.getId());
            case CUSTOMER -> ShipmentSpecs.sentBy(me.getId());
        };
    }
}

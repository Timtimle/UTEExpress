package vn.edu.ute.uteexpress.service;

import vn.edu.ute.uteexpress.dto.EventView;
import vn.edu.ute.uteexpress.dto.TrackingView;
import vn.edu.ute.uteexpress.entity.Branch;
import vn.edu.ute.uteexpress.entity.Shipment;
import vn.edu.ute.uteexpress.entity.TrackingEvent;
import vn.edu.ute.uteexpress.entity.User;
import vn.edu.ute.uteexpress.enums.ShipmentStatus;
import vn.edu.ute.uteexpress.event.ShipmentChangedEvent;
import vn.edu.ute.uteexpress.exception.BusinessException;
import vn.edu.ute.uteexpress.repository.ShipmentRepository;
import vn.edu.ute.uteexpress.repository.TrackingEventRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Nơi duy nhất được đổi trạng thái vận đơn và ghi hành trình. */
@Service
public class TrackingService {

    /** Các mốc đáng báo cho người gửi. */
    private static final Set<ShipmentStatus> NOTIFY_SENDER = EnumSet.of(
            ShipmentStatus.PICKED_UP, ShipmentStatus.OUT_FOR_DELIVERY, ShipmentStatus.DELIVERED,
            ShipmentStatus.DELIVERY_FAILED, ShipmentStatus.RETURNING, ShipmentStatus.RETURNED);

    private final TrackingEventRepository eventRepository;
    private final ShipmentRepository shipmentRepository;
    private final NotificationService notificationService;
    private final ApplicationEventPublisher events;

    public TrackingService(TrackingEventRepository eventRepository, ShipmentRepository shipmentRepository,
                           NotificationService notificationService, ApplicationEventPublisher events) {
        this.eventRepository = eventRepository;
        this.shipmentRepository = shipmentRepository;
        this.notificationService = notificationService;
        this.events = events;
    }

    /** Chuyển trạng thái (nếu quy trình cho phép) rồi ghi một dòng hành trình. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void changeStatus(Shipment shipment, ShipmentStatus next, String description, Branch location, User actor) {
        if (!shipment.getStatus().canTransitionTo(next)) {
            throw new BusinessException("Vận đơn " + shipment.getTrackingCode() + " đang ở trạng thái \""
                    + shipment.getStatus().getLabel() + "\" nên không thể chuyển sang \"" + next.getLabel() + "\"");
        }
        shipment.setStatus(next);
        record(shipment, description, location, actor);
        if (NOTIFY_SENDER.contains(next)) {
            notificationService.send(shipment.getSender(), next.getLabel() + ": " + shipment.getTrackingCode(),
                    description, "/shipments/" + shipment.getId());
        }
    }

    /** Ghi hành trình mà không đổi trạng thái, ví dụ khi hàng hoàn rời một bưu cục. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void record(Shipment shipment, String description, Branch location, User actor) {
        TrackingEvent event = new TrackingEvent();
        event.setShipment(shipment);
        event.setStatus(shipment.getStatus());
        event.setDescription(description);
        event.setLocation(location == null ? null : location.getName());
        event.setActor(actor);
        eventRepository.save(event);

        Set<Long> branchIds = new LinkedHashSet<>();
        branchIds.add(shipment.getOriginBranch().getId());
        branchIds.add(shipment.getDestinationBranch().getId());
        if (shipment.getCurrentBranch() != null) {
            branchIds.add(shipment.getCurrentBranch().getId());
        }
        events.publishEvent(new ShipmentChangedEvent(shipment.getTrackingCode(), new EventView(event), branchIds));
    }

    /** Hành trình đầy đủ (kèm người thao tác), mới nhất trước. */
    @Transactional(readOnly = true)
    public List<TrackingEvent> history(Long shipmentId) {
        return eventRepository.findByShipmentIdOrderByCreatedAtDescIdDesc(shipmentId);
    }

    /** Tra cứu công khai theo mã, không cần đăng nhập. */
    @Transactional(readOnly = true)
    public Optional<TrackingView> track(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        return shipmentRepository.findByTrackingCode(code.trim().toUpperCase())
                .map(s -> new TrackingView(s, history(s.getId()).stream().map(EventView::new).toList()));
    }
}

package vn.edu.ute.uteexpress.service;

import vn.edu.ute.uteexpress.entity.CashCollection;
import vn.edu.ute.uteexpress.entity.Shipment;
import vn.edu.ute.uteexpress.entity.User;
import vn.edu.ute.uteexpress.enums.CashType;
import vn.edu.ute.uteexpress.enums.CodStatus;
import vn.edu.ute.uteexpress.enums.FeePayer;
import vn.edu.ute.uteexpress.enums.ShipmentStatus;
import vn.edu.ute.uteexpress.exception.BusinessException;
import vn.edu.ute.uteexpress.exception.NotFoundException;
import vn.edu.ute.uteexpress.repository.CashCollectionRepository;
import vn.edu.ute.uteexpress.repository.ShipmentRepository;
import vn.edu.ute.uteexpress.repository.UserRepository;
import vn.edu.ute.uteexpress.security.UserPrincipal;
import vn.edu.ute.uteexpress.util.ViewUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Công việc của shipper: lấy hàng, giao hàng, thu tiền. */
@Service
public class DeliveryService {

    private final ShipmentRepository shipmentRepository;
    private final UserRepository userRepository;
    private final CashCollectionRepository cashRepository;
    private final TrackingService trackingService;
    private final NotificationService notificationService;
    private final FileStorageService storage;

    public DeliveryService(ShipmentRepository shipmentRepository, UserRepository userRepository,
                           CashCollectionRepository cashRepository, TrackingService trackingService,
                           NotificationService notificationService, FileStorageService storage) {
        this.shipmentRepository = shipmentRepository;
        this.userRepository = userRepository;
        this.cashRepository = cashRepository;
        this.trackingService = trackingService;
        this.notificationService = notificationService;
        this.storage = storage;
    }

    @Transactional(readOnly = true)
    public List<Shipment> pickups(Long shipperId) {
        return shipmentRepository.findByPickupShipperIdAndStatusOrderByIdAsc(shipperId, ShipmentStatus.PICKUP_ASSIGNED);
    }

    @Transactional(readOnly = true)
    public List<Shipment> deliveries(Long shipperId) {
        return shipmentRepository.findByDeliveryShipperIdAndStatusInOrderByIdAsc(shipperId,
                List.of(ShipmentStatus.DELIVERY_ASSIGNED, ShipmentStatus.OUT_FOR_DELIVERY));
    }

    @Transactional(readOnly = true)
    public long deliveredToday(Long shipperId) {
        return shipmentRepository.countDeliveredSince(shipperId, LocalDate.now().atStartOfDay());
    }

    /** Đã lấy hàng; nếu người gửi trả cước thì shipper thu luôn. */
    @Transactional
    public void confirmPickup(Long id, UserPrincipal principal) {
        Shipment s = pickupTask(id, principal);
        User shipper = s.getPickupShipper();
        String description = shipper.getFullName() + " đã lấy hàng";
        trackingService.changeStatus(s, ShipmentStatus.PICKED_UP, description, s.getOriginBranch(), shipper);
        if (s.getFeePayer() == FeePayer.SENDER) {
            collect(s, shipper, CashType.SHIPPING_FEE, s.getTotalFee());
            s.setFeePaid(true);
        }
    }

    /** Không lấy được hàng: đơn quay về hàng chờ để bưu cục phân công lại. */
    @Transactional
    public void failPickup(Long id, String reason, UserPrincipal principal) {
        Shipment s = pickupTask(id, principal);
        User shipper = s.getPickupShipper();
        String why = requireReason(reason);
        trackingService.changeStatus(s, ShipmentStatus.PENDING, "Chưa lấy được hàng. Lý do: " + why, s.getOriginBranch(), shipper);
        s.setPickupShipper(null);
        notificationService.notifyManagers(s.getOriginBranch().getId(), "Chưa lấy được hàng: " + s.getTrackingCode(),
                why, "/shipments/" + s.getId());
    }

    @Transactional
    public void startDelivery(Long id, UserPrincipal principal) {
        Shipment s = deliveryTask(id, principal);
        trackingService.changeStatus(s, ShipmentStatus.OUT_FOR_DELIVERY,
                s.getDeliveryShipper().getFullName() + " đang giao hàng đến người nhận", s.getCurrentBranch(), s.getDeliveryShipper());
        s.setDeliveryAttempts(s.getDeliveryAttempts() + 1);
    }

    /** Giao thành công. Khoản COD và cước người nhận trả được ghi vào sổ tiền shipper đang giữ. */
    @Transactional
    public void complete(Long id, MultipartFile proof, UserPrincipal principal) {
        Shipment s = deliveryTask(id, principal);
        User shipper = s.getDeliveryShipper();
         String description = "Giao hàng thành công cho " + ViewUtils.maskName(s.getReceiverName());
        long collected = s.getAmountToCollect();
        if (collected > 0) {
            description += ", đã thu " + ViewUtils.money(collected);
        }
        trackingService.changeStatus(s, ShipmentStatus.DELIVERED, description, s.getDestinationBranch(), shipper);
        s.setDeliveredAt(LocalDateTime.now());
        s.setCurrentBranch(null);
        s.setFailReason(null);
        if (s.getCodAmount() > 0) {
            collect(s, shipper, CashType.COD, s.getCodAmount());
            s.setCodStatus(CodStatus.COLLECTED);
        }
        if (s.getFeePayer() == FeePayer.RECEIVER) {
            collect(s, shipper, CashType.SHIPPING_FEE, s.getTotalFee());
            s.setFeePaid(true);
        }
        if (proof != null && !proof.isEmpty()) {
            s.setProofImage(storage.saveImage(proof, FileStorageService.PROOFS));
        }
    }

    @Transactional
    public void fail(Long id, String reason, UserPrincipal principal) {
        Shipment s = deliveryTask(id, principal);
        String why = requireReason(reason);
        trackingService.changeStatus(s, ShipmentStatus.DELIVERY_FAILED,
                "Giao lần " + s.getDeliveryAttempts() + " chưa thành công. Lý do: " + why,
                s.getDestinationBranch(), s.getDeliveryShipper());
        s.setFailReason(why);
        notificationService.notifyManagers(s.getDestinationBranch().getId(),
                "Giao chưa thành công: " + s.getTrackingCode(), why, "/shipments/" + s.getId());
    }

    private Shipment pickupTask(Long id, UserPrincipal principal) {
        return shipmentRepository.findById(id)
                .filter(s -> s.getPickupShipper() != null && s.getPickupShipper().getId().equals(principal.getId()))
                .orElseThrow(() -> new NotFoundException("Đơn lấy hàng này không được giao cho bạn"));
    }

    private Shipment deliveryTask(Long id, UserPrincipal principal) {
        return shipmentRepository.findById(id)
                .filter(s -> s.getDeliveryShipper() != null && s.getDeliveryShipper().getId().equals(principal.getId()))
                .orElseThrow(() -> new NotFoundException("Đơn giao hàng này không được giao cho bạn"));
    }

    private void collect(Shipment s, User shipper, CashType type, long amount) {
        if (amount <= 0) {
            return;
        }
        CashCollection cash = new CashCollection();
        cash.setShipment(s);
        cash.setShipper(shipper);
        cash.setBranch(shipper.getBranch());
        cash.setType(type);
        cash.setAmount(amount);
        cashRepository.save(cash);
    }

    private static String requireReason(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new BusinessException("Nhập lý do để bưu cục xử lý tiếp");
        }
        String trimmed = reason.trim();
        return trimmed.length() > 200 ? trimmed.substring(0, 200) : trimmed;
    }
}

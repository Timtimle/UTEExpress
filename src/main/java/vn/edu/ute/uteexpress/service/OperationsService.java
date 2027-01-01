package vn.edu.ute.uteexpress.service;

import vn.edu.ute.uteexpress.config.AppProperties;
import vn.edu.ute.uteexpress.entity.Branch;
import vn.edu.ute.uteexpress.entity.Shipment;
import vn.edu.ute.uteexpress.entity.User;
import vn.edu.ute.uteexpress.enums.CodStatus;
import vn.edu.ute.uteexpress.enums.Role;
import vn.edu.ute.uteexpress.enums.ShipmentStatus;
import vn.edu.ute.uteexpress.exception.BusinessException;
import vn.edu.ute.uteexpress.exception.NotFoundException;
import vn.edu.ute.uteexpress.repository.ShipmentRepository;
import vn.edu.ute.uteexpress.repository.UserRepository;
import vn.edu.ute.uteexpress.security.UserPrincipal;
import vn.edu.ute.uteexpress.util.ViewUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * Nghiệp vụ tại bưu cục, do quản lý thực hiện. Thao tác hàng loạt chạy trong một giao dịch:
 * một vận đơn không hợp lệ thì cả lô được giữ nguyên.
 */
@Service
public class OperationsService {

    private final ShipmentRepository shipmentRepository;
    private final UserRepository userRepository;
    private final TrackingService trackingService;
    private final NotificationService notificationService;
    private final int maxAttempts;

    public OperationsService(ShipmentRepository shipmentRepository, UserRepository userRepository,
                             TrackingService trackingService, NotificationService notificationService,
                             AppProperties properties) {
        this.shipmentRepository = shipmentRepository;
        this.userRepository = userRepository;
        this.trackingService = trackingService;
        this.notificationService = notificationService;
        this.maxAttempts = properties.getFee().getMaxDeliveryAttempts();
    }

    /** Phân công (hoặc đổi) shipper đến lấy hàng. */
    @Transactional
    public int assignPickup(List<Long> ids, Long shipperId, UserPrincipal principal) {
        User manager = actor(principal);
        User shipper = shipperOf(shipperId, principal);
        List<Shipment> shipments = load(ids);
        for (Shipment s : shipments) {
            requireBranch(s, s.getOriginBranch(), principal);
            String description = "Đã phân công " + shipper.getFullName() + " đến lấy hàng";
            s.setPickupShipper(shipper);
            if (s.getStatus() == ShipmentStatus.PICKUP_ASSIGNED) {
                trackingService.record(s, description, s.getOriginBranch(), manager);
            } else {
                trackingService.changeStatus(s, ShipmentStatus.PICKUP_ASSIGNED, description, s.getOriginBranch(), manager);
            }
        }
        notificationService.send(shipper, "Bạn có " + shipments.size() + " đơn cần lấy",
                "Mở danh sách việc để xem địa chỉ lấy hàng", "/shipper/tasks?tab=pickup");
        return shipments.size();
    }

    /** Nhập kho hàng do shipper vừa lấy về. */
    @Transactional
    public int receive(List<Long> ids, UserPrincipal principal) {
        User manager = actor(principal);
        List<Shipment> shipments = load(ids);
        for (Shipment s : shipments) {
            requireBranch(s, s.getOriginBranch(), principal);
            s.setCurrentBranch(s.getOriginBranch());
            trackingService.changeStatus(s, ShipmentStatus.IN_WAREHOUSE,
                    "Hàng đã về " + s.getOriginBranch().getName(), s.getOriginBranch(), manager);
        }
        return shipments.size();
    }

    /** Phân công (hoặc đổi) shipper đi giao; chỉ làm được tại bưu cục giao. */
    @Transactional
    public int assignDelivery(List<Long> ids, Long shipperId, UserPrincipal principal) {
        User manager = actor(principal);
        User shipper = shipperOf(shipperId, principal);
        List<Shipment> shipments = load(ids);
        for (Shipment s : shipments) {
            requireBranch(s, s.getCurrentBranch(), principal);
            if (!Objects.equals(s.getCurrentBranch().getId(), s.getDestinationBranch().getId())) {
                throw new BusinessException("Vận đơn " + s.getTrackingCode() + " chưa đến bưu cục giao "
                        + s.getDestinationBranch().getName() + ", hãy xếp vào chuyến trung chuyển");
            }
            if (s.getDeliveryAttempts() >= maxAttempts) {
                throw new BusinessException("Vận đơn " + s.getTrackingCode() + " đã giao " + maxAttempts
                        + " lần không thành công, hãy chuyển hoàn");
            }
            String description = "Đã phân công " + shipper.getFullName() + " đi giao";
            s.setDeliveryShipper(shipper);
            if (s.getStatus() == ShipmentStatus.DELIVERY_ASSIGNED) {
                trackingService.record(s, description, s.getCurrentBranch(), manager);
            } else {
                trackingService.changeStatus(s, ShipmentStatus.DELIVERY_ASSIGNED, description, s.getCurrentBranch(), manager);
            }
        }
        notificationService.send(shipper, "Bạn có " + shipments.size() + " đơn cần giao",
                "Mở danh sách việc để xem địa chỉ giao hàng", "/shipper/tasks?tab=delivery");
        return shipments.size();
    }

    /** Bắt đầu hoàn hàng về người gửi. Tiền thu hộ không còn được thu. */
    @Transactional
    public void startReturn(Long id, UserPrincipal principal) {
        Shipment s = load(List.of(id)).get(0);
        requireBranch(s, s.getCurrentBranch(), principal);
        trackingService.changeStatus(s, ShipmentStatus.RETURNING,
                "Chuyển hoàn về người gửi" + (s.getFailReason() == null ? "" : ". Lý do: " + s.getFailReason()),
                s.getCurrentBranch(), actor(principal));
        if (s.getCodStatus() == CodStatus.WAITING) {
            s.setCodStatus(CodStatus.CANCELLED);
        }
    }

    /** Trả hàng tận tay người gửi tại bưu cục gửi; thu cước nếu người nhận chưa trả. */
    @Transactional
    public void completeReturn(Long id, UserPrincipal principal) {
        Shipment s = load(List.of(id)).get(0);
        requireBranch(s, s.getCurrentBranch(), principal);
        Branch branch = s.getOriginBranch();
        if (!Objects.equals(s.getCurrentBranch().getId(), branch.getId())) {
            throw new BusinessException("Hàng chưa về đến bưu cục gửi " + branch.getName());
        }
        String description = "Đã trả hàng cho người gửi";
        if (!s.isFeePaid()) {
            description += ", thu cước " + ViewUtils.money(s.getTotalFee());
            s.setFeePaid(true);
        }
        trackingService.changeStatus(s, ShipmentStatus.RETURNED, description, branch, actor(principal));
        s.setCurrentBranch(null);
    }

    private List<Shipment> load(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("Chọn ít nhất một vận đơn");
        }
        List<Shipment> shipments = shipmentRepository.findAllById(ids);
        if (shipments.size() != ids.stream().distinct().count()) {
            throw new NotFoundException("Có vận đơn không tồn tại trong danh sách đã chọn");
        }
        return shipments;
    }

    private User actor(UserPrincipal principal) {
        return userRepository.findById(principal.getId()).orElseThrow();
    }

    private User shipperOf(Long shipperId, UserPrincipal principal) {
        if (shipperId == null) {
            throw new BusinessException("Chọn nhân viên giao nhận");
        }
        return userRepository.findById(shipperId)
                .filter(u -> u.getRole() == Role.SHIPPER && u.isEnabled() && !u.isLocked())
                .filter(u -> u.getBranch() != null && u.getBranch().getId().equals(principal.getBranchId()))
                .orElseThrow(() -> new BusinessException("Nhân viên giao nhận không thuộc bưu cục của bạn"));
    }

    private static void requireBranch(Shipment s, Branch expected, UserPrincipal principal) {
        if (expected == null || !expected.getId().equals(principal.getBranchId())) {
            throw new BusinessException("Vận đơn " + s.getTrackingCode() + " không nằm tại bưu cục của bạn");
        }
    }
}

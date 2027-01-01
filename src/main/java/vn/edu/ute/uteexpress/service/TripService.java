package vn.edu.ute.uteexpress.service;

import vn.edu.ute.uteexpress.dto.TripForm;
import vn.edu.ute.uteexpress.entity.Branch;
import vn.edu.ute.uteexpress.entity.Shipment;
import vn.edu.ute.uteexpress.entity.Trip;
import vn.edu.ute.uteexpress.entity.User;
import vn.edu.ute.uteexpress.enums.ShipmentStatus;
import vn.edu.ute.uteexpress.enums.TripStatus;
import vn.edu.ute.uteexpress.exception.BusinessException;
import vn.edu.ute.uteexpress.exception.NotFoundException;
import vn.edu.ute.uteexpress.repository.BranchRepository;
import vn.edu.ute.uteexpress.repository.ShipmentRepository;
import vn.edu.ute.uteexpress.repository.TripRepository;
import vn.edu.ute.uteexpress.repository.UserRepository;
import vn.edu.ute.uteexpress.security.UserPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Chuyến xe trung chuyển: bưu cục gửi xuất bến, bưu cục nhận xác nhận đến. */
@Service
public class TripService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final TripRepository tripRepository;
    private final ShipmentRepository shipmentRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final TrackingService trackingService;
    private final NotificationService notificationService;

    public TripService(TripRepository tripRepository, ShipmentRepository shipmentRepository,
                       BranchRepository branchRepository, UserRepository userRepository,
                       TrackingService trackingService, NotificationService notificationService) {
        this.tripRepository = tripRepository;
        this.shipmentRepository = shipmentRepository;
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
        this.trackingService = trackingService;
        this.notificationService = notificationService;
    }

    /** Hàng tại bưu cục đang chờ chuyển đi. */
    @Transactional(readOnly = true)
    public List<Shipment> readyToTransfer(Long branchId) {
        return shipmentRepository.findReadyToTransfer(branchId);
    }

    /** Nơi vận đơn cần tới: bưu cục giao, hoặc bưu cục gửi nếu đang hoàn. */
    public static Branch targetOf(Shipment s) {
        return s.getStatus() == ShipmentStatus.RETURNING ? s.getOriginBranch() : s.getDestinationBranch();
    }

    @Transactional
    public Trip depart(TripForm form, UserPrincipal principal) {
        Branch from = branchRepository.findById(principal.getBranchId()).orElseThrow();
        Branch to = branchRepository.findById(form.getToBranchId())
                .filter(Branch::isActive)
                .orElseThrow(() -> new BusinessException("Bưu cục đến không hợp lệ"));
        if (from.getId().equals(to.getId())) {
            throw new BusinessException("Bưu cục đến phải khác bưu cục đi");
        }
        User manager = userRepository.findById(principal.getId()).orElseThrow();

        Set<Long> chosen = new HashSet<>(form.getShipmentIds());
        List<Shipment> shipments = shipmentRepository.findReadyToTransfer(from.getId()).stream()
                .filter(s -> chosen.contains(s.getId())).toList();
        if (shipments.isEmpty() || shipments.size() != chosen.size()) {
            throw new BusinessException("Có vận đơn không còn trong kho, hãy tải lại trang và chọn lại");
        }

        for (Shipment s : shipments) {
            // Đi thẳng tới nơi cần đến, hoặc ghé kho trung chuyển
            if (!to.isHub() && !Objects.equals(targetOf(s).getId(), to.getId())) {
                throw new BusinessException("Vận đơn " + s.getTrackingCode() + " cần đến " + targetOf(s).getName()
                        + ", không thể gửi tới " + to.getName());
            }
        }

        LocalDateTime now = LocalDateTime.now();
        Trip trip = new Trip();
        trip.setCode(newCode(now));
        trip.setFromBranch(from);
        trip.setToBranch(to);
        trip.setVehiclePlate(form.getVehiclePlate().trim().toUpperCase());
        trip.setDriverName(form.getDriverName().trim());
        trip.setDriverPhone(form.getDriverPhone());
        trip.setDepartedAt(now);
        trip.setCreatedBy(manager);
        trip.getShipments().addAll(shipments);
        tripRepository.save(trip);

        String description = "Rời " + from.getName() + ", chuyển đến " + to.getName() + " (chuyến " + trip.getCode() + ")";
        for (Shipment s : shipments) {
            if (s.getStatus() == ShipmentStatus.RETURNING) {
                trackingService.record(s, description, from, manager);
            } else {
                trackingService.changeStatus(s, ShipmentStatus.IN_TRANSIT, description, from, manager);
            }
            s.setCurrentBranch(null);
        }
        notificationService.notifyManagers(to.getId(), "Chuyến " + trip.getCode() + " đang đến",
                shipments.size() + " kiện từ " + from.getName() + ", xe " + trip.getVehiclePlate(),
                "/manager/trips/" + trip.getId());
        return trip;
    }

    private String newCode(LocalDateTime now) {
        String code;
        do {
            code = "C" + now.format(DateTimeFormatter.ofPattern("yyMMdd")) + (1000 + RANDOM.nextInt(9000));
        } while (tripRepository.existsByCode(code));
        return code;
    }

    @Transactional
    public Trip arrive(Long id, UserPrincipal principal) {
        Trip trip = get(id, principal);
        Branch to = trip.getToBranch();
        if (!to.getId().equals(principal.getBranchId())) {
            throw new BusinessException("Chỉ bưu cục đến mới xác nhận được chuyến này");
        }
        if (trip.getStatus() == TripStatus.ARRIVED) {
            throw new BusinessException("Chuyến này đã được xác nhận trước đó");
        }
        User manager = userRepository.findById(principal.getId()).orElseThrow();
        trip.setStatus(TripStatus.ARRIVED);
        trip.setArrivedAt(LocalDateTime.now());
        String description = "Đã đến " + to.getName();
        for (Shipment s : trip.getShipments()) {
            s.setCurrentBranch(to);
            if (s.getStatus() == ShipmentStatus.RETURNING) {
                trackingService.record(s, description, to, manager);
            } else {
                trackingService.changeStatus(s, ShipmentStatus.IN_WAREHOUSE, description, to, manager);
            }
        }
        return trip;
    }

    /** Chỉ hai bưu cục đầu và cuối chuyến được xem. */
    @Transactional(readOnly = true)
    public Trip get(Long id, UserPrincipal principal) {
        return tripRepository.findById(id)
                .filter(t -> t.getFromBranch().getId().equals(principal.getBranchId())
                        || t.getToBranch().getId().equals(principal.getBranchId()))
                .orElseThrow(() -> new NotFoundException("Không tìm thấy chuyến"));
    }

    @Transactional(readOnly = true)
    public Page<Trip> list(Long branchId, int page, int size) {
        return tripRepository.findByBranch(branchId, PageRequest.of(Math.max(page, 0), size));
    }

    /** Số kiện theo id chuyến, để danh sách không phải nạp toàn bộ hàng của từng chuyến. */
    @Transactional(readOnly = true)
    public Map<Long, Long> shipmentCounts(List<Trip> trips) {
        Map<Long, Long> counts = new HashMap<>();
        if (!trips.isEmpty()) {
            tripRepository.countShipments(trips.stream().map(Trip::getId).toList())
                    .forEach(row -> counts.put((Long) row[0], (Long) row[1]));
        }
        return counts;
    }

    @Transactional(readOnly = true)
    public long countIncoming(Long branchId) {
        return tripRepository.countIncoming(branchId);
    }
}

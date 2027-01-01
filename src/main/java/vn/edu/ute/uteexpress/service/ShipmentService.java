package vn.edu.ute.uteexpress.service;

import vn.edu.ute.uteexpress.dto.FeeQuote;
import vn.edu.ute.uteexpress.dto.ShipmentFilter;
import vn.edu.ute.uteexpress.dto.ShipmentForm;
import vn.edu.ute.uteexpress.entity.Branch;
import vn.edu.ute.uteexpress.entity.Province;
import vn.edu.ute.uteexpress.entity.Shipment;
import vn.edu.ute.uteexpress.entity.User;
import vn.edu.ute.uteexpress.enums.CodStatus;
import vn.edu.ute.uteexpress.enums.ShipmentStatus;
import vn.edu.ute.uteexpress.exception.BusinessException;
import vn.edu.ute.uteexpress.exception.NotFoundException;
import vn.edu.ute.uteexpress.repository.BranchRepository;
import vn.edu.ute.uteexpress.repository.ProvinceRepository;
import vn.edu.ute.uteexpress.repository.ServicePackageRepository;
import vn.edu.ute.uteexpress.repository.ShipmentRepository;
import vn.edu.ute.uteexpress.repository.ShipmentSpecs;
import vn.edu.ute.uteexpress.repository.UserRepository;
import vn.edu.ute.uteexpress.repository.VoucherRepository;
import vn.edu.ute.uteexpress.security.ShipmentAccess;
import vn.edu.ute.uteexpress.security.UserPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Tạo, hủy, tìm kiếm vận đơn. Các bước vận hành nằm ở OperationsService, DeliveryService, TripService. */
@Service
public class ShipmentService {

    /** Bỏ các ký tự dễ nhầm: 0/O, 1/I/L. */
    private static final String CODE_CHARS = "23456789ABCDEFGHJKMNPQRSTUVWXYZ";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final ShipmentRepository shipmentRepository;
    private final UserRepository userRepository;
    private final ProvinceRepository provinceRepository;
    private final BranchRepository branchRepository;
    private final ServicePackageRepository packageRepository;
    private final VoucherRepository voucherRepository;
    private final ShippingFeeService feeService;
    private final TrackingService trackingService;
    private final NotificationService notificationService;
    private final ShipmentAccess access;

    public ShipmentService(ShipmentRepository shipmentRepository, UserRepository userRepository,
                           ProvinceRepository provinceRepository, BranchRepository branchRepository,
                           ServicePackageRepository packageRepository, VoucherRepository voucherRepository,
                           ShippingFeeService feeService, TrackingService trackingService,
                           NotificationService notificationService, ShipmentAccess access) {
        this.shipmentRepository = shipmentRepository;
        this.userRepository = userRepository;
        this.provinceRepository = provinceRepository;
        this.branchRepository = branchRepository;
        this.packageRepository = packageRepository;
        this.voucherRepository = voucherRepository;
        this.feeService = feeService;
        this.trackingService = trackingService;
        this.notificationService = notificationService;
        this.access = access;
    }

    @Transactional
    public Shipment create(ShipmentForm form, UserPrincipal principal) {
        User sender = userRepository.findById(principal.getId())
                .orElseThrow(() -> new NotFoundException("Không tìm thấy tài khoản"));
        // Luôn tính lại cước ở máy chủ, không dùng số do trình duyệt gửi lên
        FeeQuote quote = feeService.quote(form);
        if (quote.getVoucher() != null && voucherRepository.consume(quote.getVoucher().getId()) == 0) {
            throw new BusinessException("Mã giảm giá vừa hết lượt sử dụng");
        }
        Province from = provinceRepository.findById(form.getSenderProvinceId()).orElseThrow();
        Province to = provinceRepository.findById(form.getReceiverProvinceId()).orElseThrow();

        Shipment s = new Shipment();
        s.setTrackingCode(newTrackingCode());
        s.setSender(sender);
        s.setSenderName(form.getSenderName().trim());
        s.setSenderPhone(form.getSenderPhone());
        s.setSenderAddress(form.getSenderAddress().trim());
        s.setSenderProvince(from);
        s.setReceiverName(form.getReceiverName().trim());
        s.setReceiverPhone(form.getReceiverPhone());
        s.setReceiverAddress(form.getReceiverAddress().trim());
        s.setReceiverProvince(to);
        s.setGoodsName(form.getGoodsName().trim());
        s.setGoodsType(form.getGoodsType());
        s.setWeight(form.getWeight());
        s.setLengthCm(orZero(form.getLengthCm()));
        s.setWidthCm(orZero(form.getWidthCm()));
        s.setHeightCm(orZero(form.getHeightCm()));
        s.setDeclaredValue(orZero(form.getDeclaredValue()));
        s.setNote(form.getNote());
        s.setServicePackage(packageRepository.findById(form.getServicePackageId()).orElseThrow());
        s.setShippingFee(quote.getShippingFee());
        s.setInsuranceFee(quote.getInsuranceFee());
        s.setCodFee(quote.getCodFee());
        s.setDiscount(quote.getDiscount());
        s.setTotalFee(quote.getTotalFee());
        s.setVoucher(quote.getVoucher());
        s.setFeePayer(form.getFeePayer());
        s.setCodAmount(orZero(form.getCodAmount()));
        s.setCodStatus(s.getCodAmount() > 0 ? CodStatus.WAITING : CodStatus.NONE);
        s.setOriginBranch(branchFor(from));
        s.setDestinationBranch(branchFor(to));
        s.setExpectedDeliveryDate(quote.getExpectedDate());
        shipmentRepository.save(s);

        trackingService.record(s, "Đơn hàng đã được tạo, chờ bưu cục cử người đến lấy", null, sender);
        notificationService.notifyManagers(s.getOriginBranch().getId(), "Có đơn mới cần lấy hàng",
                s.getTrackingCode() + ", lấy tại " + s.getSenderAddress(), "/shipments/" + s.getId());
        return s;
    }

    @Transactional
    public void cancel(Long id, UserPrincipal principal) {
        Shipment s = getAccessible(id, principal);
        if (!s.getStatus().isCancellable()) {
            throw new BusinessException("Chỉ hủy được đơn khi hàng chưa được lấy");
        }
        User actor = userRepository.findById(principal.getId()).orElseThrow();
        trackingService.changeStatus(s, ShipmentStatus.CANCELLED, "Người gửi đã hủy đơn", null, actor);
        if (s.getCodStatus() == CodStatus.WAITING) {
            s.setCodStatus(CodStatus.CANCELLED);
        }
        if (s.getVoucher() != null) {
            voucherRepository.release(s.getVoucher().getId());
        }
        if (s.getPickupShipper() != null) {
            notificationService.send(s.getPickupShipper(), "Đơn đã hủy: " + s.getTrackingCode(),
                    "Người gửi đã hủy đơn, không cần đến lấy hàng", "/shipper/tasks");
        }
    }

    /** Lấy vận đơn nếu người dùng được phép xem; ngược lại báo như không tồn tại. */
    @Transactional(readOnly = true)
    public Shipment getAccessible(Long id, UserPrincipal principal) {
        return shipmentRepository.findById(id)
                .filter(s -> access.canView(principal, s))
                .orElseThrow(() -> new NotFoundException("Không tìm thấy vận đơn"));
    }

    /** Tìm theo mã (quét mã vạch) trong phạm vi người dùng được xem. */
    @Transactional(readOnly = true)
    public Shipment getAccessibleByCode(String code, UserPrincipal principal) {
        return shipmentRepository.findByTrackingCode(code == null ? "" : code.trim().toUpperCase())
                .filter(s -> access.canView(principal, s))
                .orElseThrow(() -> new NotFoundException("Không có vận đơn mang mã này trong phạm vi của bạn"));
    }

    @Transactional(readOnly = true)
    public Page<Shipment> search(Specification<Shipment> scope, ShipmentFilter filter, int page, int size) {
        return shipmentRepository.findAll(scope.and(ShipmentSpecs.matching(filter)),
                PageRequest.of(Math.max(page, 0), size, Sort.by(Sort.Direction.DESC, "id")));
    }

    @Transactional(readOnly = true)
    public long count(Specification<Shipment> scope) {
        return shipmentRepository.count(scope);
    }

    /** Dữ liệu xuất CSV, giới hạn 5.000 dòng mỗi lần. */
    @Transactional(readOnly = true)
    public List<Shipment> export(Specification<Shipment> scope, ShipmentFilter filter) {
        return search(scope, filter, 0, 5000).getContent();
    }

    private Branch branchFor(Province province) {
        return branchRepository.findFirstByProvinceIdAndActiveTrueOrderByIdAsc(province.getId())
                .or(() -> branchRepository.findFirstByProvinceRegionAndHubTrueAndActiveTrueOrderByIdAsc(province.getRegion()))
                .orElseThrow(() -> new BusinessException("UTEExpress chưa có bưu cục phục vụ " + province.getName()));
    }

    private String newTrackingCode() {
        String prefix = "UTE" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        String code;
        do {
            StringBuilder sb = new StringBuilder(prefix);
            for (int i = 0; i < 5; i++) {
                sb.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
            }
            code = sb.toString();
        } while (shipmentRepository.existsByTrackingCode(code));
        return code;
    }

    private static int orZero(Integer value) {
        return value == null ? 0 : value;
    }

    private static long orZero(Long value) {
        return value == null ? 0 : value;
    }
}

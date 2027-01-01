package vn.edu.ute.uteexpress.config;

import vn.edu.ute.uteexpress.entity.*;
import vn.edu.ute.uteexpress.enums.*;
import vn.edu.ute.uteexpress.repository.*;
import vn.edu.ute.uteexpress.service.TripService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Tạo danh mục và dữ liệu mẫu khi CSDL còn trống (app.seed-demo = true).
 * Mọi tài khoản mẫu dùng chung mật khẩu 123456.
 */
@Component
public class DemoDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);
    private static final String PASSWORD = "123456";

    private final AppProperties properties;
    private final PasswordEncoder passwordEncoder;
    private final ProvinceRepository provinceRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final ServicePackageRepository packageRepository;
    private final PricingRuleRepository pricingRepository;
    private final VoucherRepository voucherRepository;
    private final ShipmentRepository shipmentRepository;
    private final TrackingEventRepository eventRepository;
    private final TripRepository tripRepository;
    private final CashCollectionRepository cashRepository;
    private final NotificationRepository notificationRepository;

    /** Cố định hạt giống để lần nào cũng ra cùng một bộ dữ liệu. */
    private final Random random = new Random(2026);
    private final Map<String, Province> provinces = new HashMap<>();
    private final Map<String, Branch> branches = new HashMap<>();
    private int sequence;

    public DemoDataSeeder(AppProperties properties, PasswordEncoder passwordEncoder,
                          ProvinceRepository provinceRepository, BranchRepository branchRepository,
                          UserRepository userRepository, ServicePackageRepository packageRepository,
                          PricingRuleRepository pricingRepository, VoucherRepository voucherRepository,
                          ShipmentRepository shipmentRepository, TrackingEventRepository eventRepository,
                          TripRepository tripRepository, CashCollectionRepository cashRepository,
                          NotificationRepository notificationRepository) {
        this.properties = properties;
        this.passwordEncoder = passwordEncoder;
        this.provinceRepository = provinceRepository;
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
        this.packageRepository = packageRepository;
        this.pricingRepository = pricingRepository;
        this.voucherRepository = voucherRepository;
        this.shipmentRepository = shipmentRepository;
        this.eventRepository = eventRepository;
        this.tripRepository = tripRepository;
        this.cashRepository = cashRepository;
        this.notificationRepository = notificationRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!properties.isSeedDemo() || provinceRepository.count() > 0) {
            return;
        }
        seedProvinces();
        seedBranches();
        seedPricing();
        seedShipments(seedUsers());
        log.info("Đã tạo dữ liệu mẫu. Đăng nhập bằng admin / {} (các tài khoản khác xem README.md)", PASSWORD);
    }

    /** 34 tỉnh, thành phố trực thuộc trung ương từ ngày 01/07/2025. */
    private void seedProvinces() {
        addProvinces(Region.NORTH, "HNO:Hà Nội", "HPH:Hải Phòng", "QNI:Quảng Ninh", "BNI:Bắc Ninh", "HYE:Hưng Yên",
                "NBI:Ninh Bình", "PTH:Phú Thọ", "TNG:Thái Nguyên", "LCA:Lào Cai", "TQU:Tuyên Quang", "CBA:Cao Bằng",
                "LSO:Lạng Sơn", "LCH:Lai Châu", "DBI:Điện Biên", "SLA:Sơn La");
        addProvinces(Region.CENTRAL, "THO:Thanh Hóa", "NAN:Nghệ An", "HTI:Hà Tĩnh", "QTR:Quảng Trị", "HUE:Huế",
                "DNA:Đà Nẵng", "QNG:Quảng Ngãi", "GLA:Gia Lai", "DLA:Đắk Lắk", "KHO:Khánh Hòa", "LDO:Lâm Đồng");
        addProvinces(Region.SOUTH, "HCM:TP. Hồ Chí Minh", "DNI:Đồng Nai", "TNI:Tây Ninh", "CTH:Cần Thơ", "VLO:Vĩnh Long",
                "DTH:Đồng Tháp", "CMA:Cà Mau", "AGI:An Giang");
    }

    private void addProvinces(Region region, String... items) {
        for (String item : items) {
            String[] parts = item.split(":");
            provinces.put(parts[0], provinceRepository.save(new Province(parts[0], parts[1], region)));
        }
    }

    private void seedBranches() {
        addBranch("HCM01", "Kho trung chuyển Thủ Đức", "1 Võ Văn Ngân, phường Thủ Đức", "HCM", "02838000001", true);
        addBranch("HNO01", "Kho trung chuyển Long Biên", "Đường Nguyễn Văn Linh, phường Long Biên", "HNO", "02438000001", true);
        addBranch("DNA01", "Kho trung chuyển Liên Chiểu", "Đường Nguyễn Lương Bằng, phường Liên Chiểu", "DNA", "02368000001", true);
        addBranch("CTH01", "Bưu cục Ninh Kiều", "Đường 30 Tháng 4, phường Ninh Kiều", "CTH", "02928000001", false);
        addBranch("DNI01", "Bưu cục Biên Hòa", "Đường Đồng Khởi, phường Tam Hiệp", "DNI", "02518000001", false);
        addBranch("LDO01", "Bưu cục Đà Lạt", "Đường Phan Đình Phùng, phường Xuân Hương", "LDO", "02638000001", false);
        addBranch("KHO01", "Bưu cục Nha Trang", "Đường 23 Tháng 10, phường Tây Nha Trang", "KHO", "02588000001", false);
        addBranch("HUE01", "Bưu cục Huế", "Đường Hùng Vương, phường Thuận Hóa", "HUE", "02348000001", false);
        addBranch("NAN01", "Bưu cục Vinh", "Đường Lê Lợi, phường Thành Vinh", "NAN", "02388000001", false);
        addBranch("HPH01", "Bưu cục Lê Chân", "Đường Tô Hiệu, phường Lê Chân", "HPH", "02258000001", false);
    }

    private void addBranch(String code, String name, String address, String province, String phone, boolean hub) {
        Branch b = new Branch();
        b.setCode(code);
        b.setName(name);
        b.setAddress(address + ", " + provinces.get(province).getName());
        b.setProvince(provinces.get(province));
        b.setPhone(phone);
        b.setHub(hub);
        branches.put(province, branchRepository.save(b));
    }

    private void seedPricing() {
        addRule(Zone.INNER_PROVINCE, 16_500, 2000, 2_500);
        addRule(Zone.INTRA_REGION, 25_000, 1000, 4_000);
        addRule(Zone.INTER_REGION, 32_000, 500, 6_500);

        addPackage("TIETKIEM", "Tiết kiệm", "Giá thấp nhất, hợp với hàng không gấp", "1.00", 2, 3, 5);
        addPackage("NHANH", "Nhanh", "Ưu tiên xếp chuyến trong ngày", "1.30", 1, 2, 3);
        addPackage("HOATOC", "Hỏa tốc", "Lấy và chuyển ngay chuyến gần nhất", "2.00", 0, 1, 2);

        LocalDate today = LocalDate.now();
        addVoucher("CHAOBAN", "Giảm 20% cước cho đơn đầu tiên", DiscountType.PERCENT, 20, 15_000, 0, today.minusDays(30), today.plusDays(60), 500);
        addVoucher("UTE10K", "Giảm 10.000 đ cho cước từ 30.000 đ", DiscountType.AMOUNT, 10_000, 0, 30_000, today.minusDays(10), today.plusDays(30), 200);
        addVoucher("HETHAN", "Ưu đãi đã kết thúc", DiscountType.PERCENT, 50, 20_000, 0, today.minusDays(60), today.minusDays(30), 100);
    }

    private void addRule(Zone zone, long baseFee, int baseWeight, long extraFee) {
        PricingRule rule = new PricingRule();
        rule.setZone(zone);
        rule.setBaseFee(baseFee);
        rule.setBaseWeight(baseWeight);
        rule.setExtraFee(extraFee);
        pricingRepository.save(rule);
    }

    private void addPackage(String code, String name, String description, String multiplier, int inner, int intra, int inter) {
        ServicePackage p = new ServicePackage();
        p.setCode(code);
        p.setName(name);
        p.setDescription(description);
        p.setMultiplier(new BigDecimal(multiplier));
        p.setInnerDays(inner);
        p.setIntraDays(intra);
        p.setInterDays(inter);
        p.setSortOrder(++sequence);
        packageRepository.save(p);
    }

    private void addVoucher(String code, String description, DiscountType type, long value, long max, long minFee,
                            LocalDate start, LocalDate end, int quantity) {
        Voucher v = new Voucher();
        v.setCode(code);
        v.setDescription(description);
        v.setDiscountType(type);
        v.setDiscountValue(value);
        v.setMaxDiscount(max);
        v.setMinFee(minFee);
        v.setStartDate(start);
        v.setEndDate(end);
        v.setQuantity(quantity);
        voucherRepository.save(v);
    }

    private Map<String, User> seedUsers() {
        Map<String, User> users = new HashMap<>();
        addUser(users, "admin", "Quản trị hệ thống", Role.ADMIN, null, null);
        addUser(users, "manager.hcm", "Lê Thị Thu Hà", Role.MANAGER, "HCM", null);
        addUser(users, "manager.hn", "Phạm Đức Minh", Role.MANAGER, "HNO", null);
        addUser(users, "manager.dn", "Võ Quốc Bảo", Role.MANAGER, "DNA", null);
        addUser(users, "shipper.hcm1", "Nguyễn Văn Tài", Role.SHIPPER, "HCM", null);
        addUser(users, "shipper.hcm2", "Trần Hoàng Phúc", Role.SHIPPER, "HCM", null);
        addUser(users, "shipper.hn1", "Đỗ Mạnh Cường", Role.SHIPPER, "HNO", null);
        addUser(users, "shipper.hn2", "Bùi Thanh Sơn", Role.SHIPPER, "HNO", null);
        addUser(users, "shipper.dn1", "Hồ Ngọc Khánh", Role.SHIPPER, "DNA", null);
        addUser(users, "khach1", "Nguyễn Mộc Lan", Role.CUSTOMER, "HCM", "25 Lê Văn Việt, phường Tăng Nhơn Phú");
        addUser(users, "khach2", "Trần Gia Huy", Role.CUSTOMER, "HCM", "118 Đặng Văn Bi, phường Thủ Đức");
        addUser(users, "khach3", "Hoàng Thảo Vy", Role.CUSTOMER, "HNO", "9 Ngọc Lâm, phường Bồ Đề");
        addUser(users, "khach4", "Lương Nhật Quang", Role.CUSTOMER, "DNA", "62 Tôn Đức Thắng, phường Hòa Khánh");
        return users;
    }

    /** Với nhân viên, area là tỉnh đặt bưu cục làm việc; với khách, area là tỉnh đang ở. */
    private void addUser(Map<String, User> users, String username, String fullName, Role role, String area, String address) {
        User u = new User();
        u.setUsername(username);
        u.setEmail(username + "@example.com");
        u.setPassword(passwordEncoder.encode(PASSWORD));
        u.setFullName(fullName);
        u.setPhone(String.format("09010000%02d", users.size() + 1));
        u.setRole(role);
        u.setBranch(role == Role.MANAGER || role == Role.SHIPPER ? branches.get(area) : null);
        u.setAddress(address);
        u.setProvince(role == Role.CUSTOMER ? provinces.get(area) : null);
        u.setEnabled(true);
        users.put(username, userRepository.save(u));
    }

    // ----- Vận đơn mẫu -----

    private void seedShipments(Map<String, User> users) {
        List<Shipment> onTruck = new ArrayList<>();
        ShipmentStatus[] recent = {
                ShipmentStatus.PENDING, ShipmentStatus.PENDING, ShipmentStatus.PENDING, ShipmentStatus.PICKUP_ASSIGNED,
                ShipmentStatus.PICKUP_ASSIGNED, ShipmentStatus.PICKED_UP, ShipmentStatus.PICKED_UP,
                ShipmentStatus.IN_WAREHOUSE, ShipmentStatus.IN_WAREHOUSE, ShipmentStatus.IN_WAREHOUSE,
                ShipmentStatus.IN_TRANSIT, ShipmentStatus.IN_TRANSIT, ShipmentStatus.IN_TRANSIT,
                ShipmentStatus.DELIVERY_ASSIGNED, ShipmentStatus.DELIVERY_ASSIGNED, ShipmentStatus.OUT_FOR_DELIVERY,
                ShipmentStatus.OUT_FOR_DELIVERY, ShipmentStatus.DELIVERY_FAILED, ShipmentStatus.CANCELLED};
        for (int i = 0; i < recent.length; i++) {
            // Đơn đang giao phải là đơn đã đến bưu cục giao: chọn tuyến nội thành để dễ thử
            boolean delivering = recent[i].getStep() == 3;
            String to = recent[i] == ShipmentStatus.IN_TRANSIT ? "HNO"
                    : recent[i] == ShipmentStatus.IN_WAREHOUSE ? (i % 2 == 0 ? "DNA" : "HNO")
                    : delivering ? "HCM" : pick("HCM", "HNO", "DNA", "CTH");
            Shipment s = addShipment(users, users.get(pick("khach1", "khach1", "khach2")), recent[i], to, delivering ? 1 : 0);
            if (recent[i] == ShipmentStatus.IN_TRANSIT) {
                onTruck.add(s);
            }
        }
        seedTrip(users.get("manager.hcm"), onTruck);
        // Lịch sử 28 ngày gần nhất để biểu đồ có số liệu. Đơn liên tỉnh cần hơn 3 ngày mới giao xong.
        for (int day = 2; day <= 28; day++) {
            int perDay = 2 + random.nextInt(4);
            for (int i = 0; i < perDay; i++) {
                User sender = users.get(pick("khach1", "khach1", "khach2", "khach3", "khach4"));
                String to = day < 4 ? sender.getProvince().getCode() : pick("HCM", "HNO", "DNA");
                addShipment(users, sender, ShipmentStatus.DELIVERED, to, day);
            }
        }
        Notification welcome = new Notification();
        welcome.setUser(users.get("khach1"));
        welcome.setTitle("Chào mừng bạn đến với UTEExpress");
        welcome.setContent("Nhập mã CHAOBAN khi tạo đơn để được giảm 20% cước");
        welcome.setLink("/customer/shipments/new");
        notificationRepository.save(welcome);
    }

    private Shipment addShipment(Map<String, User> users, User sender, ShipmentStatus target, String to, int daysAgo) {
        Province from = sender.getProvince();
        List<ServicePackage> packages = packageRepository.findByActiveTrueOrderBySortOrderAsc();
        ServicePackage servicePackage = packages.get(random.nextInt(packages.size()));
        Zone zone = from.getCode().equals(to) ? Zone.INNER_PROVINCE
                : from.getRegion() == provinces.get(to).getRegion() ? Zone.INTRA_REGION : Zone.INTER_REGION;
        String[] goods = pick("Áo sơ mi linen:FASHION", "Sách giáo trình:DOCUMENT", "Tai nghe không dây:ELECTRONICS",
                "Bộ ly thủy tinh:FRAGILE", "Cà phê rang xay:FOOD", "Kem chống nắng:COSMETICS").split(":");
        LocalDateTime created = LocalDateTime.now().minusDays(daysAgo).minusHours(daysAgo == 0 ? 2 : 6)
                .minusMinutes(random.nextInt(60));

        Shipment s = new Shipment();
        s.setCreatedAt(created);
        s.setTrackingCode("UTE" + created.format(DateTimeFormatter.ofPattern("yyMMdd"))
                + String.format("M%04d", ++sequence));
        s.setSender(sender);
        s.setSenderName(sender.getFullName());
        s.setSenderPhone(sender.getPhone());
        s.setSenderAddress(sender.getAddress());
        s.setSenderProvince(from);
        s.setReceiverName(pick("Lý Bảo Châu", "Phan Anh Tuấn", "Đinh Ngọc Diệp", "Mai Xuân Trường", "Tạ Minh Khôi", "Cao Thùy Dung"));
        s.setReceiverPhone(String.format("09120%05d", random.nextInt(100_000)));
        s.setReceiverAddress((10 + random.nextInt(200)) + " " + pick("Nguyễn Trãi", "Trần Phú", "Lê Duẩn", "Hai Bà Trưng"));
        s.setReceiverProvince(provinces.get(to));
        s.setGoodsName(goods[0]);
        s.setGoodsType(GoodsType.valueOf(goods[1]));
        s.setWeight(300 + random.nextInt(8) * 400);
        s.setServicePackage(servicePackage);
        s.setCodAmount(random.nextInt(4) == 0 ? 0 : (long) (2 + random.nextInt(12)) * 50_000);
        s.setDeclaredValue(s.getCodAmount());
        long fee = zone == Zone.INNER_PROVINCE ? 16_500 : zone == Zone.INTRA_REGION ? 25_000 : 32_000;
        s.setShippingFee(servicePackage.getMultiplier().multiply(BigDecimal.valueOf(fee)).longValue() / 500 * 500);
        s.setTotalFee(s.getShippingFee());
        s.setFeePayer(random.nextInt(3) == 0 ? FeePayer.RECEIVER : FeePayer.SENDER);
        s.setCodStatus(s.getCodAmount() > 0 ? CodStatus.WAITING : CodStatus.NONE);
        s.setOriginBranch(branches.get(from.getCode()));
        s.setDestinationBranch(branches.get(to));
        s.setExpectedDeliveryDate(created.toLocalDate().plusDays(servicePackage.daysFor(zone) + 1L));
        shipmentRepository.save(s);
        playJourney(s, target, users, created);
        return s;
    }

    /** Diễn lại từng bước cho tới trạng thái đích, mỗi bước cách nhau vài chục phút tới vài giờ. */
    private void playJourney(Shipment s, ShipmentStatus target, Map<String, User> users, LocalDateTime start) {
        Branch origin = s.getOriginBranch();
        Branch destination = s.getDestinationBranch();
        boolean remote = !origin.getId().equals(destination.getId());
        boolean old = target == ShipmentStatus.DELIVERED;
        int gap = old ? 180 : 15;
        User pickup = users.get(shipperAt(origin));
        User delivery = users.get(shipperAt(destination));
        User originManager = users.get(managerAt(origin));
        User destinationManager = users.get(managerAt(destination));

        LocalDateTime t = start;
        log(s, ShipmentStatus.PENDING, "Đơn hàng đã được tạo, chờ bưu cục cử người đến lấy", null, s.getSender(), t);
        if (target == ShipmentStatus.PENDING) {
            return;
        }
        if (target == ShipmentStatus.CANCELLED) {
            log(s, target, "Người gửi đã hủy đơn", null, s.getSender(), t.plusMinutes(gap));
            s.setCodStatus(s.getCodAmount() > 0 ? CodStatus.CANCELLED : CodStatus.NONE);
            return;
        }
        s.setPickupShipper(pickup);
        log(s, ShipmentStatus.PICKUP_ASSIGNED, "Đã phân công " + pickup.getFullName() + " đến lấy hàng", origin, originManager, t = t.plusMinutes(gap));
        if (target == ShipmentStatus.PICKUP_ASSIGNED) {
            return;
        }
        log(s, ShipmentStatus.PICKED_UP, pickup.getFullName() + " đã lấy hàng", origin, pickup, t = t.plusMinutes(gap));
        if (s.getFeePayer() == FeePayer.SENDER) {
            s.setFeePaid(true);
            addCash(s, pickup, CashType.SHIPPING_FEE, s.getTotalFee(), old, originManager, t);
        }
        if (target == ShipmentStatus.PICKED_UP) {
            return;
        }
        s.setCurrentBranch(origin);
        log(s, ShipmentStatus.IN_WAREHOUSE, "Hàng đã về " + origin.getName(), origin, originManager, t = t.plusMinutes(gap));
        if (target == ShipmentStatus.IN_WAREHOUSE) {
            return;
        }
        if (remote) {
            s.setCurrentBranch(null);
            log(s, ShipmentStatus.IN_TRANSIT, "Rời " + origin.getName() + ", chuyển đến " + destination.getName(), origin, originManager, t = t.plusMinutes(gap));
            if (target == ShipmentStatus.IN_TRANSIT) {
                return;
            }
            s.setCurrentBranch(destination);
            log(s, ShipmentStatus.IN_WAREHOUSE, "Đã đến " + destination.getName(), destination, destinationManager, t = t.plusHours(24));
        }
        s.setDeliveryShipper(delivery);
        log(s, ShipmentStatus.DELIVERY_ASSIGNED, "Đã phân công " + delivery.getFullName() + " đi giao", destination, destinationManager, t = t.plusMinutes(gap));
        if (target == ShipmentStatus.DELIVERY_ASSIGNED) {
            return;
        }
        s.setDeliveryAttempts(1);
        log(s, ShipmentStatus.OUT_FOR_DELIVERY, delivery.getFullName() + " đang giao hàng đến người nhận", destination, delivery, t = t.plusMinutes(gap));
        if (target == ShipmentStatus.OUT_FOR_DELIVERY) {
            return;
        }
        if (target == ShipmentStatus.DELIVERY_FAILED) {
            s.setFailReason("Người nhận hẹn giao lại ngày mai");
            log(s, target, "Giao lần 1 chưa thành công. Lý do: " + s.getFailReason(), destination, delivery, t.plusMinutes(gap));
            return;
        }
        t = t.plusMinutes(gap);
        log(s, ShipmentStatus.DELIVERED, "Giao hàng thành công cho " + s.getReceiverName(), destination, delivery, t);
        s.setDeliveredAt(t);
        s.setCurrentBranch(null);
        boolean settled = t.isBefore(LocalDateTime.now().minusDays(6));
        if (s.getCodAmount() > 0) {
            addCash(s, delivery, CashType.COD, s.getCodAmount(), settled, destinationManager, t);
            s.setCodStatus(settled ? (t.isBefore(LocalDateTime.now().minusDays(10)) ? CodStatus.PAID : CodStatus.SUBMITTED) : CodStatus.COLLECTED);
            s.setCodPaidAt(s.getCodStatus() == CodStatus.PAID ? t.plusDays(3) : null);
        }
        if (s.getFeePayer() == FeePayer.RECEIVER) {
            s.setFeePaid(true);
            addCash(s, delivery, CashType.SHIPPING_FEE, s.getTotalFee(), settled, destinationManager, t);
        }
    }

    private void log(Shipment s, ShipmentStatus status, String description, Branch location, User actor, LocalDateTime time) {
        s.setStatus(status);
        TrackingEvent event = new TrackingEvent();
        event.setShipment(s);
        event.setStatus(status);
        event.setDescription(description);
        event.setLocation(location == null ? null : location.getName());
        event.setActor(actor);
        event.setCreatedAt(time);
        eventRepository.save(event);
    }

    private void addCash(Shipment s, User shipper, CashType type, long amount, boolean submitted, User manager, LocalDateTime time) {
        CashCollection cash = new CashCollection();
        cash.setShipment(s);
        cash.setShipper(shipper);
        cash.setBranch(shipper.getBranch());
        cash.setType(type);
        cash.setAmount(amount);
        cash.setCreatedAt(time);
        if (submitted) {
            cash.setStatus(CashStatus.SUBMITTED);
            cash.setSubmittedAt(time.plusHours(8));
            cash.setReceivedBy(manager);
        }
        cashRepository.save(cash);
    }

    private void seedTrip(User manager, List<Shipment> shipments) {
        Trip trip = new Trip();
        trip.setCode("C" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd")) + "DEMO");
        trip.setFromBranch(branches.get("HCM"));
        trip.setToBranch(TripService.targetOf(shipments.get(0)));
        trip.setVehiclePlate("51D-123.45");
        trip.setDriverName("Phùng Văn Lộc");
        trip.setDriverPhone("0909000123");
        trip.setDepartedAt(LocalDateTime.now().minusHours(1));
        trip.setCreatedBy(manager);
        trip.getShipments().addAll(shipments);
        tripRepository.save(trip);
    }

    private static String managerAt(Branch branch) {
        return switch (branch.getCode()) {
            case "HNO01" -> "manager.hn";
            case "DNA01" -> "manager.dn";
            default -> "manager.hcm";
        };
    }

    private String shipperAt(Branch branch) {
        return switch (branch.getCode()) {
            case "HNO01" -> pick("shipper.hn1", "shipper.hn2");
            case "DNA01" -> "shipper.dn1";
            default -> pick("shipper.hcm1", "shipper.hcm2");
        };
    }

    private String pick(String... options) {
        return options[random.nextInt(options.length)];
    }
}

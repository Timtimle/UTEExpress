package vn.edu.ute.uteexpress.service;

import vn.edu.ute.uteexpress.dto.BranchStat;
import vn.edu.ute.uteexpress.dto.DayPoint;
import vn.edu.ute.uteexpress.enums.Role;
import vn.edu.ute.uteexpress.enums.ShipmentStatus;
import vn.edu.ute.uteexpress.repository.ShipmentRepository;
import vn.edu.ute.uteexpress.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Số liệu cho các trang tổng quan. */
@Service
public class StatsService {

    private static final DateTimeFormatter DAY_LABEL = DateTimeFormatter.ofPattern("dd/MM");

    private final ShipmentRepository shipmentRepository;
    private final UserRepository userRepository;

    public StatsService(ShipmentRepository shipmentRepository, UserRepository userRepository) {
        this.shipmentRepository = shipmentRepository;
        this.userRepository = userRepository;
    }

    /** Số đơn theo trạng thái. Khóa là tên enum dạng chuỗi để JSP đọc được bằng counts['PENDING']. */
    @Transactional(readOnly = true)
    public Map<String, Long> statusCounts() {
        return toCounts(shipmentRepository.countByStatus());
    }

    @Transactional(readOnly = true)
    public Map<String, Long> statusCountsForSender(Long senderId) {
        return toCounts(shipmentRepository.countByStatusForSender(senderId));
    }

    @Transactional(readOnly = true)
    public Map<String, Long> statusCountsForBranch(Long branchId) {
        return toCounts(shipmentRepository.countByStatusForBranch(branchId));
    }

    @Transactional(readOnly = true)
    public List<DayPoint> daily(int days) {
        LocalDate start = LocalDate.now().minusDays(days - 1L);
        return toSeries(shipmentRepository.dailyTotals(start.atStartOfDay()), start, days);
    }

    @Transactional(readOnly = true)
    public List<DayPoint> dailyForBranch(int days, Long branchId) {
        LocalDate start = LocalDate.now().minusDays(days - 1L);
        return toSeries(shipmentRepository.dailyTotalsForBranch(start.atStartOfDay(), branchId), start, days);
    }

    @Transactional(readOnly = true)
    public List<BranchStat> topBranches(int days, int limit) {
        return shipmentRepository.topBranches(LocalDate.now().minusDays(days - 1L).atStartOfDay(), PageRequest.of(0, limit))
                .stream().map(row -> new BranchStat((String) row[0], number(row[1]), number(row[2]))).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> userCounts() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (Role role : Role.values()) {
            counts.put(role.name(), userRepository.countByRole(role));
        }
        return counts;
    }

    private static Map<String, Long> toCounts(List<Object[]> rows) {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (ShipmentStatus status : ShipmentStatus.values()) {
            counts.put(status.name(), 0L);
        }
        long total = 0;
        for (Object[] row : rows) {
            long value = number(row[1]);
            counts.put(((ShipmentStatus) row[0]).name(), value);
            total += value;
        }
        counts.put("ALL", total);
        return counts;
    }

    /** Điền cả những ngày không có đơn để biểu đồ liền mạch. */
    private static List<DayPoint> toSeries(List<Object[]> rows, LocalDate start, int days) {
        Map<LocalDate, long[]> byDay = new HashMap<>();
        for (Object[] row : rows) {
            LocalDate day = LocalDate.of((int) number(row[0]), (int) number(row[1]), (int) number(row[2]));
            byDay.put(day, new long[]{number(row[3]), number(row[4])});
        }
        List<DayPoint> series = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            LocalDate day = start.plusDays(i);
            long[] value = byDay.getOrDefault(day, new long[2]);
            series.add(new DayPoint(day.format(DAY_LABEL), value[0], value[1]));
        }
        return series;
    }

    private static long number(Object value) {
        return value == null ? 0 : ((Number) value).longValue();
    }
}

package vn.edu.ute.uteexpress.repository;

import vn.edu.ute.uteexpress.dto.ShipmentFilter;
import vn.edu.ute.uteexpress.entity.Shipment;
import vn.edu.ute.uteexpress.enums.ShipmentStatus;
import org.springframework.data.jpa.domain.Specification;

import java.util.Collection;

/** Các mảnh điều kiện truy vấn vận đơn, ghép lại bằng Specification.and(). */
public final class ShipmentSpecs {

    private ShipmentSpecs() {
    }

    public static Specification<Shipment> all() {
        return (root, query, cb) -> cb.conjunction();
    }

    /** Điều kiện người dùng nhập trên thanh tìm kiếm. */
    public static Specification<Shipment> matching(ShipmentFilter f) {
        Specification<Shipment> spec = all();
        if (f.getKeyword() != null && !f.getKeyword().isBlank()) {
            String like = "%" + f.getKeyword().trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("trackingCode")), like),
                    cb.like(cb.lower(root.get("receiverName")), like),
                    cb.like(root.get("receiverPhone"), like),
                    cb.like(cb.lower(root.get("senderName")), like),
                    cb.like(root.get("senderPhone"), like)));
        }
        if (f.getStatus() != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), f.getStatus()));
        }
        if (f.getCodStatus() != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("codStatus"), f.getCodStatus()));
        }
        if (f.getFrom() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("createdAt"), f.getFrom().atStartOfDay()));
        }
        if (f.getTo() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.lessThan(root.get("createdAt"), f.getTo().plusDays(1).atStartOfDay()));
        }
        return spec;
    }

    public static Specification<Shipment> sentBy(Long userId) {
        return (root, query, cb) -> cb.equal(root.get("sender").get("id"), userId);
    }

    public static Specification<Shipment> hasCod() {
        return (root, query, cb) -> cb.greaterThan(root.get("codAmount"), 0L);
    }

    public static Specification<Shipment> statusIn(Collection<ShipmentStatus> statuses) {
        return (root, query, cb) -> root.get("status").in(statuses);
    }

    public static Specification<Shipment> originIs(Long branchId) {
        return (root, query, cb) -> cb.equal(root.get("originBranch").get("id"), branchId);
    }

    public static Specification<Shipment> destinationIs(Long branchId) {
        return (root, query, cb) -> cb.equal(root.get("destinationBranch").get("id"), branchId);
    }

    public static Specification<Shipment> heldAt(Long branchId) {
        return (root, query, cb) -> cb.equal(root.get("currentBranch").get("id"), branchId);
    }

    /** Vận đơn liên quan tới bưu cục: gửi từ đây, giao tại đây hoặc đang lưu ở đây. */
    public static Specification<Shipment> relatedTo(Long branchId) {
        return originIs(branchId).or(destinationIs(branchId)).or(heldAt(branchId));
    }

    public static Specification<Shipment> handledBy(Long shipperId) {
        return (root, query, cb) -> cb.or(
                cb.equal(root.get("pickupShipper").get("id"), shipperId),
                cb.equal(root.get("deliveryShipper").get("id"), shipperId));
    }
}

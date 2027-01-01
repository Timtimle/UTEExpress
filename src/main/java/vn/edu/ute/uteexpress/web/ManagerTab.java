package vn.edu.ute.uteexpress.web;

import vn.edu.ute.uteexpress.entity.Shipment;
import vn.edu.ute.uteexpress.enums.ShipmentStatus;
import vn.edu.ute.uteexpress.repository.ShipmentSpecs;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

/** Các hàng chờ công việc trên bảng điều phối của bưu cục, xếp theo thứ tự xử lý. */
public enum ManagerTab {
    PICKUP("Cần lấy"),
    RECEIVE("Chờ nhập kho"),
    TRANSFER("Chờ chuyển đi"),
    DELIVER("Cần giao"),
    ON_ROAD("Đang giao"),
    RETURN("Hàng hoàn"),
    ALL("Tất cả");

    private final String label;

    ManagerTab(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** Điều kiện lọc của hàng chờ này tại một bưu cục. */
    public Specification<Shipment> scope(Long branchId) {
        return switch (this) {
            case PICKUP -> ShipmentSpecs.originIs(branchId).and(ShipmentSpecs.statusIn(
                    List.of(ShipmentStatus.PENDING, ShipmentStatus.PICKUP_ASSIGNED)));
            case RECEIVE -> ShipmentSpecs.originIs(branchId).and(ShipmentSpecs.statusIn(
                    List.of(ShipmentStatus.PICKED_UP)));
            case TRANSFER -> ShipmentSpecs.heldAt(branchId)
                    .and(Specification.not(ShipmentSpecs.destinationIs(branchId)))
                    .and(ShipmentSpecs.statusIn(List.of(ShipmentStatus.IN_WAREHOUSE)));
            case DELIVER -> ShipmentSpecs.heldAt(branchId).and(ShipmentSpecs.destinationIs(branchId))
                    .and(ShipmentSpecs.statusIn(List.of(ShipmentStatus.IN_WAREHOUSE,
                            ShipmentStatus.DELIVERY_ASSIGNED, ShipmentStatus.DELIVERY_FAILED)));
            case ON_ROAD -> ShipmentSpecs.destinationIs(branchId).and(ShipmentSpecs.statusIn(
                    List.of(ShipmentStatus.OUT_FOR_DELIVERY)));
            case RETURN -> ShipmentSpecs.heldAt(branchId).and(ShipmentSpecs.statusIn(
                    List.of(ShipmentStatus.RETURNING)));
            case ALL -> ShipmentSpecs.relatedTo(branchId);
        };
    }
}

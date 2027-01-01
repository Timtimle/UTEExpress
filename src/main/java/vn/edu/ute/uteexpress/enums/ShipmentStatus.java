package vn.edu.ute.uteexpress.enums;

import java.util.EnumSet;
import java.util.Set;

/**
 * Vòng đời của vận đơn. Mọi thay đổi trạng thái đều phải đi qua
 * {@link #canTransitionTo(ShipmentStatus)} nên không thể "nhảy cóc" bước.
 */
public enum ShipmentStatus {
    PENDING("Chờ lấy hàng", "new"),
    PICKUP_ASSIGNED("Đã phân công lấy", "new"),
    PICKED_UP("Đã lấy hàng", "move"),
    IN_WAREHOUSE("Lưu tại bưu cục", "hold"),
    IN_TRANSIT("Đang trung chuyển", "move"),
    DELIVERY_ASSIGNED("Đã phân công giao", "hold"),
    OUT_FOR_DELIVERY("Đang giao", "move"),
    DELIVERED("Giao thành công", "done"),
    DELIVERY_FAILED("Giao chưa thành công", "fail"),
    RETURNING("Đang hoàn hàng", "fail"),
    RETURNED("Đã hoàn người gửi", "off"),
    CANCELLED("Đã hủy", "off");

    private final String label;
    /** Hậu tố lớp CSS của nhãn trạng thái (xem .st-* trong app.css). */
    private final String tone;

    ShipmentStatus(String label, String tone) {
        this.label = label;
        this.tone = tone;
    }

    public String getLabel() {
        return label;
    }

    public String getTone() {
        return tone;
    }

    /** Các trạng thái được phép đi tiếp từ trạng thái hiện tại. */
    public Set<ShipmentStatus> nextStatuses() {
        return switch (this) {
            case PENDING -> EnumSet.of(PICKUP_ASSIGNED, CANCELLED);
            case PICKUP_ASSIGNED -> EnumSet.of(PICKED_UP, PENDING, CANCELLED);
            case PICKED_UP -> EnumSet.of(IN_WAREHOUSE);
            case IN_WAREHOUSE -> EnumSet.of(IN_TRANSIT, DELIVERY_ASSIGNED);
            case IN_TRANSIT -> EnumSet.of(IN_WAREHOUSE);
            case DELIVERY_ASSIGNED -> EnumSet.of(OUT_FOR_DELIVERY);
            case OUT_FOR_DELIVERY -> EnumSet.of(DELIVERED, DELIVERY_FAILED);
            case DELIVERY_FAILED -> EnumSet.of(DELIVERY_ASSIGNED, RETURNING);
            case RETURNING -> EnumSet.of(RETURNED);
            case DELIVERED, RETURNED, CANCELLED -> EnumSet.noneOf(ShipmentStatus.class);
        };
    }

    public boolean canTransitionTo(ShipmentStatus next) {
        return nextStatuses().contains(next);
    }

    /** Vận đơn đã kết thúc, không còn thao tác nào nữa. */
    public boolean isFinished() {
        return nextStatuses().isEmpty();
    }

    /** Khách chỉ được hủy khi hàng chưa rời tay mình. */
    public boolean isCancellable() {
        return this == PENDING || this == PICKUP_ASSIGNED;
    }

    /** Bước 0..4 trên thanh tiến trình: tạo đơn, lấy hàng, trung chuyển, đang giao, hoàn tất. */
    public int getStep() {
        return switch (this) {
            case PENDING, PICKUP_ASSIGNED, CANCELLED -> 0;
            case PICKED_UP -> 1;
            case IN_WAREHOUSE, IN_TRANSIT -> 2;
            case DELIVERY_ASSIGNED, OUT_FOR_DELIVERY, DELIVERY_FAILED -> 3;
            case RETURNING -> 3;
            case DELIVERED, RETURNED -> 4;
        };
    }
}

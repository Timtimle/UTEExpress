package vn.edu.ute.uteexpress.enums;

/** Trạng thái chuyến trung chuyển. */
public enum TripStatus {
    IN_TRANSIT("Đang chạy"),
    ARRIVED("Đã đến");

    private final String label;

    TripStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

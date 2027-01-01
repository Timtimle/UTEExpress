package vn.edu.ute.uteexpress.enums;

/** Tình trạng tiền thu hộ (COD) của một vận đơn. */
public enum CodStatus {
    NONE("Không có COD"),
    WAITING("Chờ thu"),
    COLLECTED("Shipper đang giữ"),
    SUBMITTED("Đã nộp bưu cục"),
    PAID("Đã trả người gửi"),
    CANCELLED("Không thu");

    private final String label;

    CodStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

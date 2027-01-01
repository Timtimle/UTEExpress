package vn.edu.ute.uteexpress.enums;

/** Tình trạng khoản tiền shipper đang giữ. */
public enum CashStatus {
    HELD("Đang giữ"),
    SUBMITTED("Đã nộp");

    private final String label;

    CashStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

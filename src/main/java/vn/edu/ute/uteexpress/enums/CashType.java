package vn.edu.ute.uteexpress.enums;

/** Loại tiền mặt shipper thu của khách. */
public enum CashType {
    COD("Tiền thu hộ"),
    SHIPPING_FEE("Cước vận chuyển");

    private final String label;

    CashType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

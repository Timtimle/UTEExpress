package vn.edu.ute.uteexpress.enums;

/** Bên trả cước vận chuyển. */
public enum FeePayer {
    SENDER("Người gửi trả"),
    RECEIVER("Người nhận trả");

    private final String label;

    FeePayer(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

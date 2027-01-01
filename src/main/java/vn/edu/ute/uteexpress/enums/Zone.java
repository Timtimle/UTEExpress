package vn.edu.ute.uteexpress.enums;

/** Vùng cước: cùng tỉnh, cùng miền hoặc khác miền. */
public enum Zone {
    INNER_PROVINCE("Nội tỉnh"),
    INTRA_REGION("Nội miền"),
    INTER_REGION("Liên miền");

    private final String label;

    Zone(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

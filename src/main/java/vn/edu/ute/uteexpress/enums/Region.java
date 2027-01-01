package vn.edu.ute.uteexpress.enums;

/** Miền, dùng để xác định vùng tính cước. */
public enum Region {
    NORTH("Miền Bắc"),
    CENTRAL("Miền Trung"),
    SOUTH("Miền Nam");

    private final String label;

    Region(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

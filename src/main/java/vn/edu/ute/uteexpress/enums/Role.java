package vn.edu.ute.uteexpress.enums;

/** Vai trò người dùng. Spring Security dùng dạng "ROLE_" + name(). */
public enum Role {
    ADMIN("Quản trị viên", "/admin"),
    MANAGER("Quản lý bưu cục", "/manager"),
    SHIPPER("Nhân viên giao nhận", "/shipper"),
    CUSTOMER("Khách hàng", "/customer");

    private final String label;
    private final String homePath;

    Role(String label, String homePath) {
        this.label = label;
        this.homePath = homePath;
    }

    public String getLabel() {
        return label;
    }

    /** Trang làm việc mặc định sau khi đăng nhập. */
    public String getHomePath() {
        return homePath;
    }
}

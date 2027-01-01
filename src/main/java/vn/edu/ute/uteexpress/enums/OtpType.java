package vn.edu.ute.uteexpress.enums;

/** Mục đích của mã OTP. */
public enum OtpType {
    REGISTER("Kích hoạt tài khoản"),
    RESET_PASSWORD("Đặt lại mật khẩu");

    private final String label;

    OtpType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

package vn.edu.ute.uteexpress.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegisterForm {

    @Pattern(regexp = "[a-zA-Z0-9_.]{4,30}", message = "Từ 4 đến 30 ký tự, chỉ gồm chữ không dấu, số, dấu chấm và gạch dưới")
    @NotBlank(message = "Nhập tên đăng nhập")
    private String username;

    @NotBlank(message = "Nhập email")
    @Email(message = "Email không đúng định dạng")
    @Size(max = 120, message = "Tối đa 120 ký tự")
    private String email;

    @NotBlank(message = "Nhập họ tên")
    @Size(max = 100, message = "Tối đa 100 ký tự")
    private String fullName;

    @Pattern(regexp = "0\\d{9}", message = "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0")
    private String phone;

    @NotBlank(message = "Nhập mật khẩu")
    @Size(min = 6, max = 60, message = "Mật khẩu từ 6 đến 60 ký tự")
    private String password;

    private String confirmPassword;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}

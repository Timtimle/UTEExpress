package vn.edu.ute.uteexpress.dto;

import vn.edu.ute.uteexpress.entity.User;
import vn.edu.ute.uteexpress.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Form tạo, sửa tài khoản của quản trị viên và quản lý bưu cục. */
public class UserForm {

    private Long id;

    @NotBlank(message = "Nhập tên đăng nhập")
    @Pattern(regexp = "[a-zA-Z0-9_.]{4,30}", message = "Từ 4 đến 30 ký tự, chỉ gồm chữ không dấu, số, dấu chấm và gạch dưới")
    private String username;

    @NotBlank(message = "Nhập email")
    @Email(message = "Email không đúng định dạng")
    private String email;

    @NotBlank(message = "Nhập họ tên")
    @Size(max = 100, message = "Tối đa 100 ký tự")
    private String fullName;

    @Pattern(regexp = "0\\d{9}", message = "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0")
    private String phone;

    /** Bắt buộc khi tạo mới; khi sửa để trống nghĩa là giữ mật khẩu cũ. */
    private String password;

    @NotNull(message = "Chọn vai trò")
    private Role role;

    private Long branchId;

    public static UserForm of(User user) {
        UserForm form = new UserForm();
        form.id = user.getId();
        form.username = user.getUsername();
        form.email = user.getEmail();
        form.fullName = user.getFullName();
        form.phone = user.getPhone();
        form.role = user.getRole();
        form.branchId = user.getBranch() == null ? null : user.getBranch().getId();
        return form;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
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

    public void setRole(Role role) {
        this.role = role;
    }

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhone() {
        return phone;
    }

    public Role getRole() {
        return role;
    }
}

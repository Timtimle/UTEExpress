package vn.edu.ute.uteexpress.security;

import vn.edu.ute.uteexpress.entity.User;
import vn.edu.ute.uteexpress.enums.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/** Người dùng đang đăng nhập. Chỉ giữ dữ liệu đơn giản, không giữ entity. */
public class UserPrincipal implements UserDetails {

    private final Long id;
    private final String username;
    private final String password;
    private final String fullName;
    private final String email;
    private final String avatar;
    private final Role role;
    private final Long branchId;
    private final String branchName;
    private final boolean enabled;
    private final boolean locked;
    private final int tokenVersion;

    public UserPrincipal(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.password = user.getPassword();
        this.fullName = user.getFullName();
        this.email = user.getEmail();
        this.avatar = user.getAvatar();
        this.role = user.getRole();
        this.branchId = user.getBranch() == null ? null : user.getBranch().getId();
        this.branchName = user.getBranch() == null ? null : user.getBranch().getName();
        this.enabled = user.isEnabled();
        this.locked = user.isLocked();
        this.tokenVersion = user.getTokenVersion();
    }

    public boolean hasRole(Role expected) {
        return role == expected;
    }

    /** Chữ cái đầu của tên, dùng khi chưa có ảnh đại diện. */
    public String getInitial() {
        String lastName = fullName.trim().substring(fullName.trim().lastIndexOf(' ') + 1);
        return lastName.isEmpty() ? "?" : lastName.substring(0, 1).toUpperCase();
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getAvatar() {
        return avatar;
    }

    public Role getRole() {
        return role;
    }

    public Long getBranchId() {
        return branchId;
    }

    public String getBranchName() {
        return branchName;
    }

    public int getTokenVersion() {
        return tokenVersion;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonLocked() {
        return !locked;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}

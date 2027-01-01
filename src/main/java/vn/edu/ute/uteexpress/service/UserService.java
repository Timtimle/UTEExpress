package vn.edu.ute.uteexpress.service;

import vn.edu.ute.uteexpress.dto.ProfileForm;
import vn.edu.ute.uteexpress.dto.UserForm;
import vn.edu.ute.uteexpress.entity.Branch;
import vn.edu.ute.uteexpress.entity.User;
import vn.edu.ute.uteexpress.enums.Role;
import vn.edu.ute.uteexpress.exception.BusinessException;
import vn.edu.ute.uteexpress.exception.NotFoundException;
import vn.edu.ute.uteexpress.repository.BranchRepository;
import vn.edu.ute.uteexpress.repository.ProvinceRepository;
import vn.edu.ute.uteexpress.repository.UserRepository;
import vn.edu.ute.uteexpress.security.UserPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Objects;

/** Hồ sơ cá nhân và quản lý tài khoản. */
@Service
public class UserService {

    private static final int MIN_PASSWORD = 6;

    private final UserRepository userRepository;
    private final BranchRepository branchRepository;
    private final ProvinceRepository provinceRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService storage;

    public UserService(UserRepository userRepository, BranchRepository branchRepository,
                       ProvinceRepository provinceRepository, PasswordEncoder passwordEncoder,
                       FileStorageService storage) {
        this.userRepository = userRepository;
        this.branchRepository = branchRepository;
        this.provinceRepository = provinceRepository;
        this.passwordEncoder = passwordEncoder;
        this.storage = storage;
    }

    @Transactional(readOnly = true)
    public User get(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy tài khoản"));
    }

    // ----- Hồ sơ cá nhân -----

    @Transactional
    public void updateProfile(Long userId, ProfileForm form, MultipartFile avatar) {
        User user = get(userId);
        user.setFullName(form.getFullName().trim());
        user.setPhone(form.getPhone());
        user.setAddress(form.getAddress());
        user.setProvince(form.getProvinceId() == null ? null
                : provinceRepository.findById(form.getProvinceId()).orElse(null));
        if (avatar != null && !avatar.isEmpty()) {
            user.setAvatar("/uploads/avatars/" + storage.saveImage(avatar, FileStorageService.AVATARS));
        }
    }

    /** Đổi mật khẩu và vô hiệu mọi token cũ. Trả về principal mới để cấp lại token cho phiên hiện tại. */
    @Transactional
    public UserPrincipal changePassword(Long userId, String current, String next, String confirm) {
        User user = get(userId);
        if (current == null || !passwordEncoder.matches(current, user.getPassword())) {
            throw new BusinessException("Mật khẩu hiện tại không đúng");
        }
        requireStrong(next);
        if (!next.equals(confirm)) {
            throw new BusinessException("Hai lần nhập mật khẩu mới không giống nhau");
        }
        user.setPassword(passwordEncoder.encode(next));
        user.revokeTokens();
        return new UserPrincipal(user);
    }

    // ----- Quản lý tài khoản -----

    @Transactional(readOnly = true)
    public Page<User> search(String keyword, Role role, int page, int size) {
        Specification<User> spec = (root, query, cb) -> cb.conjunction();
        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + keyword.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("fullName")), like),
                    cb.like(root.get("username"), like),
                    cb.like(root.get("email"), like),
                    cb.like(root.get("phone"), like)));
        }
        if (role != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("role"), role));
        }
        return userRepository.findAll(spec, PageRequest.of(Math.max(page, 0), size, Sort.by("id")));
    }

    @Transactional(readOnly = true)
    public List<User> shippers(Long branchId) {
        return userRepository.findByRoleAndBranchIdOrderByFullNameAsc(Role.SHIPPER, branchId);
    }

    @Transactional(readOnly = true)
    public List<User> availableShippers(Long branchId) {
        return userRepository.findByRoleAndBranchIdAndEnabledTrueAndLockedFalseOrderByFullNameAsc(Role.SHIPPER, branchId);
    }

    @Transactional
    public User save(UserForm form, UserPrincipal actor) {
        boolean creating = form.getId() == null;
        User user = creating ? new User() : get(form.getId());
        String username = form.getUsername().trim().toLowerCase();
        String email = form.getEmail().trim().toLowerCase();
        if (!username.equals(user.getUsername()) && userRepository.existsByUsername(username)) {
            throw new BusinessException("Tên đăng nhập này đã có người dùng");
        }
        if (!email.equals(user.getEmail()) && userRepository.existsByEmail(email)) {
            throw new BusinessException("Email này đã được dùng cho tài khoản khác");
        }
        boolean staff = form.getRole() == Role.MANAGER || form.getRole() == Role.SHIPPER;
        if (staff && form.getBranchId() == null) {
            throw new BusinessException("Chọn bưu cục làm việc cho " + form.getRole().getLabel().toLowerCase());
        }
        if (!creating && user.getId().equals(actor.getId()) && form.getRole() != user.getRole()) {
            throw new BusinessException("Bạn không thể tự đổi vai trò của mình");
        }
        Branch branch = staff ? branchRepository.findById(form.getBranchId())
                .orElseThrow(() -> new BusinessException("Bưu cục không hợp lệ")) : null;

        boolean accessChanged = !creating && (user.getRole() != form.getRole() || !sameBranch(user.getBranch(), branch));
        user.setUsername(username);
        user.setEmail(email);
        user.setFullName(form.getFullName().trim());
        user.setPhone(form.getPhone());
        user.setRole(form.getRole());
        user.setBranch(branch);
        if (creating) {
            user.setEnabled(true);
        }
        if (creating || (form.getPassword() != null && !form.getPassword().isBlank())) {
            requireStrong(form.getPassword());
            user.setPassword(passwordEncoder.encode(form.getPassword()));
            accessChanged = !creating;
        }
        if (accessChanged) {
            user.revokeTokens();
        }
        return userRepository.save(user);
    }

    /** Quản lý bưu cục chỉ tạo, sửa được shipper của chính bưu cục mình. */
    @Transactional
    public User saveShipper(UserForm form, UserPrincipal manager) {
        if (form.getId() != null) {
            shipperOfBranch(form.getId(), manager.getBranchId());
        }
        form.setRole(Role.SHIPPER);
        form.setBranchId(manager.getBranchId());
        return save(form, manager);
    }

    @Transactional(readOnly = true)
    public User shipperOfBranch(Long id, Long branchId) {
        return userRepository.findById(id)
                .filter(u -> u.getRole() == Role.SHIPPER && u.getBranch() != null
                        && u.getBranch().getId().equals(branchId))
                .orElseThrow(() -> new NotFoundException("Không tìm thấy nhân viên trong bưu cục của bạn"));
    }

    /** Khóa hoặc mở khóa; tài khoản bị khóa mất hiệu lực đăng nhập ngay. */
    @Transactional
    public User toggleLock(Long id, UserPrincipal actor) {
        if (id.equals(actor.getId())) {
            throw new BusinessException("Bạn không thể tự khóa tài khoản của mình");
        }
        User user = get(id);
        user.setLocked(!user.isLocked());
        user.revokeTokens();
        return user;
    }

    static void requireStrong(String password) {
        if (password == null || password.length() < MIN_PASSWORD || password.length() > 60) {
            throw new BusinessException("Mật khẩu từ " + MIN_PASSWORD + " đến 60 ký tự");
        }
    }

    private static boolean sameBranch(Branch a, Branch b) {
        return Objects.equals(a == null ? null : a.getId(), b == null ? null : b.getId());
    }
}

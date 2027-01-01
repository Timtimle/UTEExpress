package vn.edu.ute.uteexpress.service;

import vn.edu.ute.uteexpress.dto.RegisterForm;
import vn.edu.ute.uteexpress.entity.User;
import vn.edu.ute.uteexpress.enums.OtpType;
import vn.edu.ute.uteexpress.enums.Role;
import vn.edu.ute.uteexpress.exception.BusinessException;
import vn.edu.ute.uteexpress.repository.UserRepository;
import vn.edu.ute.uteexpress.security.JwtService;
import vn.edu.ute.uteexpress.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Đăng ký, kích hoạt, đăng nhập và lấy lại mật khẩu. */
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager, UserRepository userRepository,
                       PasswordEncoder passwordEncoder, OtpService otpService, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.otpService = otpService;
        this.jwtService = jwtService;
    }

    /** Kết quả đăng nhập: token để gắn vào cookie hoặc trả về cho client REST. */
    public record LoginResult(String token, UserPrincipal user) {
    }

    /** Email đúng mật khẩu nhưng chưa kích hoạt: giao diện chuyển sang màn hình nhập OTP. */
    public static class NotActivatedException extends BusinessException {
        public NotActivatedException() {
            super("Tài khoản chưa được kích hoạt, hãy nhập mã đã gửi tới email của bạn");
        }
    }

    public LoginResult login(String username, String password) {
        try {
            var authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password));
            UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
            return new LoginResult(jwtService.generate(user), user);
        } catch (LockedException ex) {
            throw new BusinessException("Tài khoản đã bị khóa, hãy liên hệ quản trị viên");
        } catch (DisabledException ex) {
            throw new NotActivatedException();
        } catch (AuthenticationException ex) {
            throw new BusinessException("Tên đăng nhập hoặc mật khẩu không đúng");
        }
    }

    /** Tạo tài khoản khách hàng ở trạng thái chưa kích hoạt và gửi OTP. */
    @Transactional
    public void register(RegisterForm form) {
        String email = normalize(form.getEmail());
        String username = normalize(form.getUsername());
        // Đăng ký dở dang lần trước thì cho làm lại trên chính bản ghi cũ
        User user = userRepository.findByEmail(email).orElseGet(User::new);
        if (user.isEnabled()) {
            throw new BusinessException("Email này đã được dùng cho tài khoản khác");
        }
        if (!username.equals(user.getUsername()) && userRepository.existsByUsername(username)) {
            throw new BusinessException("Tên đăng nhập này đã có người dùng");
        }
        user.setUsername(username);
        user.setEmail(email);
        user.setFullName(form.getFullName().trim());
        user.setPhone(form.getPhone());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setRole(Role.CUSTOMER);
        userRepository.save(user);
        otpService.issue(email, OtpType.REGISTER);
    }

    @Transactional
    public void activate(String email, String code) {
        String key = normalize(email);
        otpService.verify(key, OtpType.REGISTER, code);
        User user = userRepository.findByEmail(key)
                .orElseThrow(() -> new BusinessException("Không tìm thấy tài khoản cần kích hoạt"));
        user.setEnabled(true);
    }

    @Transactional
    public void resendActivation(String email) {
        String key = normalize(email);
        if (userRepository.findByEmail(key).filter(u -> !u.isEnabled()).isPresent()) {
            otpService.issue(key, OtpType.REGISTER);
        }
    }

    /** Luôn kết thúc im lặng, để không lộ email nào có tài khoản. */
    public void forgotPassword(String email) {
        String key = normalize(email);
        if (userRepository.findByEmail(key).filter(User::isEnabled).isPresent()) {
            try {
                otpService.issue(key, OtpType.RESET_PASSWORD);
            } catch (BusinessException ignored) {
                // Mã trước đó vừa được gửi và vẫn còn dùng được
            }
        }
    }

    @Transactional
    public void resetPassword(String email, String code, String newPassword) {
        UserService.requireStrong(newPassword);
        String key = normalize(email);
        otpService.verify(key, OtpType.RESET_PASSWORD, code);
        User user = userRepository.findByEmail(key)
                .orElseThrow(() -> new BusinessException("Không tìm thấy tài khoản"));
        user.setPassword(passwordEncoder.encode(newPassword));
        user.revokeTokens();
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }
}

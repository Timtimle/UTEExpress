package vn.edu.ute.uteexpress.security;

import vn.edu.ute.uteexpress.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Nạp người dùng cho Spring Security. Cho phép đăng nhập bằng tên đăng nhập hoặc email. */
@Service
public class UserPrincipalService implements UserDetailsService {

    private final UserRepository userRepository;

    public UserPrincipalService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserPrincipal loadUserByUsername(String login) throws UsernameNotFoundException {
        String key = login == null ? "" : login.trim().toLowerCase();
        return userRepository.findByUsernameOrEmail(key, key)
                .map(UserPrincipal::new)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản"));
    }
}

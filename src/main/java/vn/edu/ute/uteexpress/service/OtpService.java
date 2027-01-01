package vn.edu.ute.uteexpress.service;

import vn.edu.ute.uteexpress.config.AppProperties;
import vn.edu.ute.uteexpress.entity.OtpToken;
import vn.edu.ute.uteexpress.enums.OtpType;
import vn.edu.ute.uteexpress.exception.BusinessException;
import vn.edu.ute.uteexpress.repository.OtpTokenRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

/** Mã OTP 6 số: có hạn dùng, giới hạn số lần nhập sai và khoảng cách giữa hai lần gửi. */
@Service
public class OtpService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final OtpTokenRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;
    private final AppProperties.Otp settings;

    public OtpService(OtpTokenRepository otpRepository, PasswordEncoder passwordEncoder,
                      MailService mailService, AppProperties properties) {
        this.otpRepository = otpRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailService = mailService;
        this.settings = properties.getOtp();
    }

    @Transactional
    public void issue(String email, OtpType type) {
        LocalDateTime now = LocalDateTime.now();
        otpRepository.findFirstByEmailAndTypeAndUsedFalseOrderByIdDesc(email, type).ifPresent(previous -> {
            if (previous.getCreatedAt().plusSeconds(settings.getResendSeconds()).isAfter(now)) {
                throw new BusinessException("Mã vừa được gửi, hãy chờ " + settings.getResendSeconds() + " giây rồi thử lại");
            }
            previous.setUsed(true);
        });

        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        OtpToken token = new OtpToken();
        token.setEmail(email);
        token.setType(type);
        token.setCodeHash(passwordEncoder.encode(code));
        token.setExpiresAt(now.plusMinutes(settings.getTtlMinutes()));
        otpRepository.save(token);

        mailService.send(email, "[UTEExpress] " + type.getLabel(),
                "Mã xác thực của bạn là: " + code + "\nMã có hiệu lực trong " + settings.getTtlMinutes()
                        + " phút. Không chia sẻ mã này cho bất kỳ ai.");
    }

    /**
     * Ném lỗi nếu mã sai. Chạy trong giao dịch riêng và không rollback khi báo lỗi,
     * nếu không thì số lần nhập sai sẽ không bao giờ được ghi lại.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, noRollbackFor = BusinessException.class)
    public void verify(String email, OtpType type, String code) {
        OtpToken token = otpRepository.findFirstByEmailAndTypeAndUsedFalseOrderByIdDesc(email, type)
                .filter(t -> t.getExpiresAt().isAfter(LocalDateTime.now()))
                .orElseThrow(() -> new BusinessException("Mã đã hết hạn, hãy bấm gửi lại mã"));
        if (token.getAttempts() >= settings.getMaxAttempts()) {
            throw new BusinessException("Bạn đã nhập sai quá nhiều lần, hãy bấm gửi lại mã");
        }
        if (code == null || !passwordEncoder.matches(code.trim(), token.getCodeHash())) {
            token.setAttempts(token.getAttempts() + 1);
            throw new BusinessException("Mã xác thực không đúng, còn "
                    + (settings.getMaxAttempts() - token.getAttempts()) + " lần thử");
        }
        token.setUsed(true);
    }
}

package vn.edu.ute.uteexpress.repository;

import vn.edu.ute.uteexpress.entity.OtpToken;
import vn.edu.ute.uteexpress.enums.OtpType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OtpTokenRepository extends JpaRepository<OtpToken, Long> {

    Optional<OtpToken> findFirstByEmailAndTypeAndUsedFalseOrderByIdDesc(String email, OtpType type);
}

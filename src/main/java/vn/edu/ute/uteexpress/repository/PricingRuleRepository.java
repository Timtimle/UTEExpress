package vn.edu.ute.uteexpress.repository;

import vn.edu.ute.uteexpress.entity.PricingRule;
import vn.edu.ute.uteexpress.enums.Zone;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PricingRuleRepository extends JpaRepository<PricingRule, Long> {

    Optional<PricingRule> findByZone(Zone zone);
}

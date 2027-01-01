package vn.edu.ute.uteexpress.service;

import vn.edu.ute.uteexpress.entity.PricingRule;
import vn.edu.ute.uteexpress.entity.Province;
import vn.edu.ute.uteexpress.enums.Region;
import vn.edu.ute.uteexpress.enums.Zone;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShippingFeeServiceTest {

    private static PricingRule rule(long baseFee, int baseWeight, long extraFee) {
        PricingRule rule = new PricingRule();
        rule.setBaseFee(baseFee);
        rule.setBaseWeight(baseWeight);
        rule.setExtraFee(extraFee);
        return rule;
    }

    private static Province province(long id, Region region) {
        Province province = new Province("P" + id, "Tỉnh " + id, region);
        province.setId(id);
        return province;
    }

    @Test
    void weightWithinBaseCostsBaseFee() {
        assertEquals(32_000, ShippingFeeService.shippingFee(rule(32_000, 500, 6_500), BigDecimal.ONE, 500));
    }

    @Test
    void everyStartedStepOf500GramIsCharged() {
        PricingRule rule = rule(32_000, 500, 6_500);
        assertEquals(38_500, ShippingFeeService.shippingFee(rule, BigDecimal.ONE, 501));
        assertEquals(51_500, ShippingFeeService.shippingFee(rule, BigDecimal.ONE, 1_800));
    }

    @Test
    void feeIsRoundedUpTo500() {
        // 16.500 x 1,3 = 21.450, làm tròn lên 21.500
        assertEquals(21_500, ShippingFeeService.shippingFee(rule(16_500, 2_000, 2_500), new BigDecimal("1.30"), 1_000));
    }

    @Test
    void surchargeAppliesOnlyAboveFreeAmount() {
        assertEquals(0, ShippingFeeService.surcharge(1_000_000, 1_000_000, 8));
        assertEquals(4_000, ShippingFeeService.surcharge(1_500_000, 1_000_000, 8));
    }

    @Test
    void zoneDependsOnProvinceAndRegion() {
        Province hcm = province(1, Region.SOUTH);
        assertEquals(Zone.INNER_PROVINCE, ShippingFeeService.zoneOf(hcm, province(1, Region.SOUTH)));
        assertEquals(Zone.INTRA_REGION, ShippingFeeService.zoneOf(hcm, province(2, Region.SOUTH)));
        assertEquals(Zone.INTER_REGION, ShippingFeeService.zoneOf(hcm, province(3, Region.NORTH)));
    }
}

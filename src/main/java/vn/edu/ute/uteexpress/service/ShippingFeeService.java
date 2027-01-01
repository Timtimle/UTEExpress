package vn.edu.ute.uteexpress.service;

import vn.edu.ute.uteexpress.config.AppProperties;
import vn.edu.ute.uteexpress.dto.FeeQuote;
import vn.edu.ute.uteexpress.dto.FeeRequest;
import vn.edu.ute.uteexpress.entity.PricingRule;
import vn.edu.ute.uteexpress.entity.Province;
import vn.edu.ute.uteexpress.entity.ServicePackage;
import vn.edu.ute.uteexpress.entity.Voucher;
import vn.edu.ute.uteexpress.enums.Zone;
import vn.edu.ute.uteexpress.exception.BusinessException;
import vn.edu.ute.uteexpress.repository.PricingRuleRepository;
import vn.edu.ute.uteexpress.repository.ProvinceRepository;
import vn.edu.ute.uteexpress.repository.ServicePackageRepository;
import vn.edu.ute.uteexpress.repository.VoucherRepository;
import vn.edu.ute.uteexpress.util.ViewUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Tính cước vận chuyển:
 * <pre>
 * cước = (cước cơ bản + số nấc 500 g vượt * phụ thu) * hệ số gói, làm tròn lên 500 đ
 * tổng = cước + phí bảo hiểm + phí thu hộ - giảm giá
 * </pre>
 */
@Service
public class ShippingFeeService {

    private static final int STEP_GRAM = 500;
    private static final BigDecimal ROUND_TO = BigDecimal.valueOf(500);

    private final ProvinceRepository provinceRepository;
    private final ServicePackageRepository packageRepository;
    private final PricingRuleRepository pricingRepository;
    private final VoucherRepository voucherRepository;
    private final AppProperties.Fee settings;

    public ShippingFeeService(ProvinceRepository provinceRepository, ServicePackageRepository packageRepository,
                              PricingRuleRepository pricingRepository, VoucherRepository voucherRepository,
                              AppProperties properties) {
        this.provinceRepository = provinceRepository;
        this.packageRepository = packageRepository;
        this.pricingRepository = pricingRepository;
        this.voucherRepository = voucherRepository;
        this.settings = properties.getFee();
    }

    @Transactional(readOnly = true)
    public FeeQuote quote(FeeRequest request) {
        Province from = findProvince(request.getSenderProvinceId());
        Province to = findProvince(request.getReceiverProvinceId());
        ServicePackage servicePackage = packageRepository.findById(request.getServicePackageId())
                .filter(ServicePackage::isActive)
                .orElseThrow(() -> new BusinessException("Gói dịch vụ không còn được cung cấp"));
        Zone zone = zoneOf(from, to);
        PricingRule rule = pricingRepository.findByZone(zone)
                .orElseThrow(() -> new BusinessException("Chưa có bảng giá cho vùng " + zone.getLabel()));

        int weight = Math.max(orZero(request.getWeight()), volumetricWeight(
                orZero(request.getLengthCm()), orZero(request.getWidthCm()), orZero(request.getHeightCm())));

        FeeQuote quote = new FeeQuote();
        quote.setZone(zone);
        quote.setChargeableWeight(weight);
        quote.setShippingFee(shippingFee(rule, servicePackage.getMultiplier(), weight));
        quote.setInsuranceFee(surcharge(orZero(request.getDeclaredValue()),
                settings.getFreeInsuranceUpTo(), settings.getInsurancePerMille()));
        quote.setCodFee(surcharge(orZero(request.getCodAmount()),
                settings.getFreeCodUpTo(), settings.getCodPerMille()));
        quote.setExpectedDate(LocalDate.now().plusDays(servicePackage.daysFor(zone)));
        applyVoucher(quote, request.getVoucherCode());
        return quote;
    }

    static Zone zoneOf(Province from, Province to) {
        if (from.getId().equals(to.getId())) {
            return Zone.INNER_PROVINCE;
        }
        return from.getRegion() == to.getRegion() ? Zone.INTRA_REGION : Zone.INTER_REGION;
    }

    /** Hàng cồng kềnh tính theo thể tích; chỉ áp dụng khi khai đủ ba chiều. */
    int volumetricWeight(int length, int width, int height) {
        return length * width * height / settings.getVolumetricDivisor();
    }

    static long shippingFee(PricingRule rule, BigDecimal multiplier, int weight) {
        int extraGram = Math.max(0, weight - rule.getBaseWeight());
        long steps = (extraGram + STEP_GRAM - 1) / STEP_GRAM;
        BigDecimal raw = BigDecimal.valueOf(rule.getBaseFee() + steps * rule.getExtraFee()).multiply(multiplier);
        return raw.divide(ROUND_TO, 0, RoundingMode.CEILING).multiply(ROUND_TO).longValueExact();
    }

    /** Phụ phí chỉ tính trên phần vượt mức miễn phí. */
    static long surcharge(long amount, long freeUpTo, int perMille) {
        return Math.max(0, amount - freeUpTo) * perMille / 1000;
    }

    private void applyVoucher(FeeQuote quote, String code) {
        if (code == null || code.isBlank()) {
            return;
        }
        Voucher voucher = voucherRepository.findByCodeIgnoreCase(code.trim())
                .filter(v -> v.isUsable(LocalDate.now()))
                .orElseThrow(() -> new BusinessException("Mã giảm giá không đúng, đã hết hạn hoặc hết lượt"));
        long discount = voucher.discountFor(quote.getShippingFee());
        if (discount == 0) {
            throw new BusinessException("Mã " + voucher.getCode() + " chỉ áp dụng cho cước từ "
                    + ViewUtils.money(voucher.getMinFee()));
        }
        quote.setDiscount(discount);
        quote.setVoucher(voucher);
    }

    private Province findProvince(Long id) {
        return provinceRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Tỉnh, thành phố không hợp lệ"));
    }

    private static int orZero(Integer value) {
        return value == null ? 0 : value;
    }

    private static long orZero(Long value) {
        return value == null ? 0 : value;
    }
}

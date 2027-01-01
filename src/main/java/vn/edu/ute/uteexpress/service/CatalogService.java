package vn.edu.ute.uteexpress.service;

import vn.edu.ute.uteexpress.dto.BranchForm;
import vn.edu.ute.uteexpress.dto.PackageForm;
import vn.edu.ute.uteexpress.dto.PricingForm;
import vn.edu.ute.uteexpress.dto.VoucherForm;
import vn.edu.ute.uteexpress.entity.Branch;
import vn.edu.ute.uteexpress.entity.PricingRule;
import vn.edu.ute.uteexpress.entity.Province;
import vn.edu.ute.uteexpress.entity.ServicePackage;
import vn.edu.ute.uteexpress.entity.Voucher;
import vn.edu.ute.uteexpress.enums.DiscountType;
import vn.edu.ute.uteexpress.exception.BusinessException;
import vn.edu.ute.uteexpress.exception.NotFoundException;
import vn.edu.ute.uteexpress.repository.BranchRepository;
import vn.edu.ute.uteexpress.repository.PricingRuleRepository;
import vn.edu.ute.uteexpress.repository.ProvinceRepository;
import vn.edu.ute.uteexpress.repository.ServicePackageRepository;
import vn.edu.ute.uteexpress.repository.VoucherRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

/** Danh mục: tỉnh thành, bưu cục, gói dịch vụ, bảng giá, mã giảm giá. */
@Service
public class CatalogService {

    private final ProvinceRepository provinceRepository;
    private final BranchRepository branchRepository;
    private final ServicePackageRepository packageRepository;
    private final PricingRuleRepository pricingRepository;
    private final VoucherRepository voucherRepository;

    public CatalogService(ProvinceRepository provinceRepository, BranchRepository branchRepository,
                          ServicePackageRepository packageRepository, PricingRuleRepository pricingRepository,
                          VoucherRepository voucherRepository) {
        this.provinceRepository = provinceRepository;
        this.branchRepository = branchRepository;
        this.packageRepository = packageRepository;
        this.pricingRepository = pricingRepository;
        this.voucherRepository = voucherRepository;
    }

    @Transactional(readOnly = true)
    public List<Province> provinces() {
        return provinceRepository.findAllByOrderByNameAsc();
    }

    // ----- Bưu cục -----

    @Transactional(readOnly = true)
    public List<Branch> activeBranches() {
        return branchRepository.findByActiveTrueOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public Page<Branch> searchBranches(String keyword, Long provinceId, boolean activeOnly, int page, int size) {
        Specification<Branch> spec = (root, query, cb) -> cb.conjunction();
        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + keyword.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("name")), like),
                    cb.like(cb.lower(root.get("code")), like),
                    cb.like(cb.lower(root.get("address")), like)));
        }
        if (provinceId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("province").get("id"), provinceId));
        }
        if (activeOnly) {
            spec = spec.and((root, query, cb) -> cb.isTrue(root.get("active")));
        }
        return branchRepository.findAll(spec, PageRequest.of(Math.max(page, 0), size, Sort.by("name")));
    }

    @Transactional(readOnly = true)
    public Branch branch(Long id) {
        return branchRepository.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy bưu cục"));
    }

    @Transactional
    public Branch saveBranch(BranchForm form) {
        Branch branch = form.getId() == null ? new Branch() : branch(form.getId());
        String code = form.getCode().trim().toUpperCase();
        if (!code.equals(branch.getCode()) && branchRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessException("Mã bưu cục " + code + " đã tồn tại");
        }
        branch.setCode(code);
        branch.setName(form.getName().trim());
        branch.setAddress(form.getAddress().trim());
        branch.setPhone(form.getPhone());
        branch.setProvince(provinceRepository.findById(form.getProvinceId())
                .orElseThrow(() -> new BusinessException("Tỉnh, thành phố không hợp lệ")));
        branch.setHub(form.isHub());
        branch.setActive(form.isActive());
        return branchRepository.save(branch);
    }

    // ----- Gói dịch vụ -----

    @Transactional(readOnly = true)
    public List<ServicePackage> activePackages() {
        return packageRepository.findByActiveTrueOrderBySortOrderAsc();
    }

    @Transactional(readOnly = true)
    public List<ServicePackage> packages() {
        return packageRepository.findAllByOrderBySortOrderAsc();
    }

    @Transactional(readOnly = true)
    public ServicePackage servicePackage(Long id) {
        return packageRepository.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy gói dịch vụ"));
    }

    @Transactional
    public ServicePackage savePackage(PackageForm form) {
        ServicePackage p = form.getId() == null ? new ServicePackage() : servicePackage(form.getId());
        String code = form.getCode().trim().toUpperCase();
        if (!code.equals(p.getCode()) && packageRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessException("Mã gói " + code + " đã tồn tại");
        }
        if (form.getId() == null) {
            p.setSortOrder((int) packageRepository.count() + 1);
        }
        p.setCode(code);
        p.setName(form.getName().trim());
        p.setDescription(form.getDescription());
        p.setMultiplier(form.getMultiplier());
        p.setInnerDays(form.getInnerDays());
        p.setIntraDays(form.getIntraDays());
        p.setInterDays(form.getInterDays());
        p.setActive(form.isActive());
        return packageRepository.save(p);
    }

    // ----- Bảng giá -----

    @Transactional(readOnly = true)
    public List<PricingRule> pricingRules() {
        return pricingRepository.findAll().stream().sorted(Comparator.comparing(PricingRule::getZone)).toList();
    }

    @Transactional
    public PricingRule savePricing(Long id, PricingForm form) {
        PricingRule rule = pricingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy bảng giá"));
        rule.setBaseFee(form.getBaseFee());
        rule.setBaseWeight(form.getBaseWeight());
        rule.setExtraFee(form.getExtraFee());
        return rule;
    }

    // ----- Mã giảm giá -----

    @Transactional(readOnly = true)
    public List<Voucher> vouchers() {
        return voucherRepository.findAllByOrderByEndDateDesc();
    }

    @Transactional(readOnly = true)
    public Voucher voucher(Long id) {
        return voucherRepository.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy mã giảm giá"));
    }

    @Transactional
    public Voucher saveVoucher(VoucherForm form) {
        Voucher v = form.getId() == null ? new Voucher() : voucher(form.getId());
        String code = form.getCode().trim().toUpperCase();
        if (!code.equals(v.getCode()) && voucherRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessException("Mã " + code + " đã tồn tại");
        }
        if (form.getEndDate().isBefore(form.getStartDate())) {
            throw new BusinessException("Ngày kết thúc phải sau ngày bắt đầu");
        }
        if (form.getDiscountType() == DiscountType.PERCENT && form.getDiscountValue() > 100) {
            throw new BusinessException("Mức giảm phần trăm tối đa là 100");
        }
        v.setCode(code);
        v.setDescription(form.getDescription());
        v.setDiscountType(form.getDiscountType());
        v.setDiscountValue(form.getDiscountValue());
        v.setMaxDiscount(form.getMaxDiscount() == null ? 0 : form.getMaxDiscount());
        v.setMinFee(form.getMinFee() == null ? 0 : form.getMinFee());
        v.setStartDate(form.getStartDate());
        v.setEndDate(form.getEndDate());
        v.setQuantity(form.getQuantity());
        v.setActive(form.isActive());
        return voucherRepository.save(v);
    }
}

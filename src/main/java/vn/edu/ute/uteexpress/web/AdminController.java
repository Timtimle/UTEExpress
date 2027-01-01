package vn.edu.ute.uteexpress.web;

import vn.edu.ute.uteexpress.dto.BranchForm;
import vn.edu.ute.uteexpress.dto.PackageForm;
import vn.edu.ute.uteexpress.dto.PricingForm;
import vn.edu.ute.uteexpress.dto.ShipmentFilter;
import vn.edu.ute.uteexpress.dto.UserForm;
import vn.edu.ute.uteexpress.dto.VoucherForm;
import vn.edu.ute.uteexpress.entity.User;
import vn.edu.ute.uteexpress.enums.DiscountType;
import vn.edu.ute.uteexpress.enums.Role;
import vn.edu.ute.uteexpress.enums.ShipmentStatus;
import vn.edu.ute.uteexpress.exception.BusinessException;
import vn.edu.ute.uteexpress.repository.ShipmentSpecs;
import vn.edu.ute.uteexpress.security.UserPrincipal;
import vn.edu.ute.uteexpress.service.CatalogService;
import vn.edu.ute.uteexpress.service.ReportService;
import vn.edu.ute.uteexpress.service.ShipmentService;
import vn.edu.ute.uteexpress.service.StatsService;
import vn.edu.ute.uteexpress.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

/** Khu vực quản trị hệ thống. */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final int PAGE_SIZE = 15;

    private final StatsService stats;
    private final ShipmentService shipmentService;
    private final UserService userService;
    private final CatalogService catalog;
    private final ReportService reportService;

    public AdminController(StatsService stats, ShipmentService shipmentService, UserService userService,
                           CatalogService catalog, ReportService reportService) {
        this.stats = stats;
        this.shipmentService = shipmentService;
        this.userService = userService;
        this.catalog = catalog;
        this.reportService = reportService;
    }

    @GetMapping
    public String dashboard(@RequestParam(defaultValue = "14") int days, Model model) {
        int range = days == 30 ? 30 : days == 7 ? 7 : 14;
        var series = stats.daily(range);
        model.addAttribute("days", range);
        model.addAttribute("series", series);
        model.addAttribute("totalCount", series.stream().mapToLong(p -> p.getCount()).sum());
        model.addAttribute("totalRevenue", series.stream().mapToLong(p -> p.getRevenue()).sum());
        model.addAttribute("counts", stats.statusCounts());
        model.addAttribute("statuses", ShipmentStatus.values());
        model.addAttribute("userCounts", stats.userCounts());
        model.addAttribute("topBranches", stats.topBranches(range, 5));
        return "admin/dashboard";
    }

    // ----- Vận đơn -----

    @GetMapping("/shipments")
    public String shipments(@ModelAttribute("filter") ShipmentFilter filter, BindingResult ignored,
                            @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("result", shipmentService.search(ShipmentSpecs.all(), filter, page, PAGE_SIZE));
        model.addAttribute("statuses", ShipmentStatus.values());
        return "admin/shipments";
    }

    @GetMapping("/shipments/export")
    public ResponseEntity<byte[]> export(@ModelAttribute("filter") ShipmentFilter filter, BindingResult ignored) {
        String csv = reportService.shipmentsCsv(shipmentService.export(ShipmentSpecs.all(), filter));
        String fileName = "van-don-" + LocalDate.now() + ".csv";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(fileName).build().toString())
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }

    // ----- Tài khoản -----

    @GetMapping("/users")
    public String users(@RequestParam(required = false) String keyword, @RequestParam(required = false) Role role,
                        @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("result", userService.search(keyword, role, page, PAGE_SIZE));
        model.addAttribute("roles", Role.values());
        model.addAttribute("keyword", keyword);
        model.addAttribute("role", role);
        return "admin/users";
    }

    @GetMapping({"/users/new", "/users/{id}"})
    public String userForm(@PathVariable(required = false) Long id, Model model) {
        model.addAttribute("form", id == null ? new UserForm() : UserForm.of(userService.get(id)));
        return userFormView(model);
    }

    @PostMapping("/users")
    public String saveUser(@Valid @ModelAttribute("form") UserForm form, BindingResult result,
                           @AuthenticationPrincipal UserPrincipal me, Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                User user = userService.save(form, me);
                flash.addFlashAttribute("success", "Đã lưu tài khoản " + user.getUsername());
                return "redirect:/admin/users";
            } catch (BusinessException ex) {
                model.addAttribute("error", ex.getMessage());
            }
        }
        model.addAttribute("errors", FormErrors.of(result));
        return userFormView(model);
    }

    @PostMapping("/users/{id}/lock")
    public String lockUser(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal me, RedirectAttributes flash) {
        User user = userService.toggleLock(id, me);
        flash.addFlashAttribute("success", (user.isLocked() ? "Đã khóa " : "Đã mở khóa ") + user.getUsername());
        return "redirect:/admin/users";
    }

    private String userFormView(Model model) {
        model.addAttribute("roles", Role.values());
        model.addAttribute("branches", catalog.activeBranches());
        return "admin/user-form";
    }

    // ----- Bưu cục -----

    @GetMapping("/branches")
    public String branches(@RequestParam(required = false) String keyword, @RequestParam(required = false) Long provinceId,
                           @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("result", catalog.searchBranches(keyword, provinceId, false, page, PAGE_SIZE));
        model.addAttribute("provinces", catalog.provinces());
        model.addAttribute("keyword", keyword);
        model.addAttribute("provinceId", provinceId);
        return "admin/branches";
    }

    @GetMapping({"/branches/new", "/branches/{id}"})
    public String branchForm(@PathVariable(required = false) Long id, Model model) {
        model.addAttribute("form", id == null ? new BranchForm() : BranchForm.of(catalog.branch(id)));
        model.addAttribute("provinces", catalog.provinces());
        return "admin/branch-form";
    }

    @PostMapping("/branches")
    public String saveBranch(@Valid @ModelAttribute("form") BranchForm form, BindingResult result,
                             Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                flash.addFlashAttribute("success", "Đã lưu " + catalog.saveBranch(form).getName());
                return "redirect:/admin/branches";
            } catch (BusinessException ex) {
                model.addAttribute("error", ex.getMessage());
            }
        }
        model.addAttribute("errors", FormErrors.of(result));
        model.addAttribute("provinces", catalog.provinces());
        return "admin/branch-form";
    }

    // ----- Gói dịch vụ và bảng giá -----

    @GetMapping("/pricing")
    public String pricing(Model model) {
        model.addAttribute("packages", catalog.packages());
        model.addAttribute("rules", catalog.pricingRules());
        return "admin/pricing";
    }

    @PostMapping("/pricing/{id}")
    public String savePricing(@PathVariable Long id, @Valid @ModelAttribute("form") PricingForm form, BindingResult result,
                              RedirectAttributes flash) {
        if (result.hasErrors()) {
            throw new BusinessException(FormErrors.of(result).values().iterator().next());
        }
        flash.addFlashAttribute("success", "Đã cập nhật cước " + catalog.savePricing(id, form).getZone().getLabel().toLowerCase());
        return "redirect:/admin/pricing";
    }

    @GetMapping({"/packages/new", "/packages/{id}"})
    public String packageForm(@PathVariable(required = false) Long id, Model model) {
        model.addAttribute("form", id == null ? new PackageForm() : PackageForm.of(catalog.servicePackage(id)));
        return "admin/package-form";
    }

    @PostMapping("/packages")
    public String savePackage(@Valid @ModelAttribute("form") PackageForm form, BindingResult result,
                              Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                flash.addFlashAttribute("success", "Đã lưu gói " + catalog.savePackage(form).getName());
                return "redirect:/admin/pricing";
            } catch (BusinessException ex) {
                model.addAttribute("error", ex.getMessage());
            }
        }
        model.addAttribute("errors", FormErrors.of(result));
        return "admin/package-form";
    }

    // ----- Mã giảm giá -----

    @GetMapping("/vouchers")
    public String vouchers(Model model) {
        model.addAttribute("vouchers", catalog.vouchers());
        model.addAttribute("today", LocalDate.now());
        return "admin/vouchers";
    }

    @GetMapping({"/vouchers/new", "/vouchers/{id}"})
    public String voucherForm(@PathVariable(required = false) Long id, Model model) {
        model.addAttribute("form", id == null ? new VoucherForm() : VoucherForm.of(catalog.voucher(id)));
        model.addAttribute("discountTypes", DiscountType.values());
        return "admin/voucher-form";
    }

    @PostMapping("/vouchers")
    public String saveVoucher(@Valid @ModelAttribute("form") VoucherForm form, BindingResult result,
                              Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                flash.addFlashAttribute("success", "Đã lưu mã " + catalog.saveVoucher(form).getCode());
                return "redirect:/admin/vouchers";
            } catch (BusinessException ex) {
                model.addAttribute("error", ex.getMessage());
            }
        }
        model.addAttribute("errors", FormErrors.of(result));
        model.addAttribute("discountTypes", DiscountType.values());
        return "admin/voucher-form";
    }
}

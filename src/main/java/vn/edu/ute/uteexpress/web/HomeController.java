package vn.edu.ute.uteexpress.web;

import vn.edu.ute.uteexpress.enums.Role;
import vn.edu.ute.uteexpress.security.UserPrincipal;
import vn.edu.ute.uteexpress.service.CatalogService;
import vn.edu.ute.uteexpress.service.TrackingService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Các trang công khai, khách vãng lai xem được. */
@Controller
public class HomeController {

    private final CatalogService catalog;
    private final TrackingService trackingService;

    public HomeController(CatalogService catalog, TrackingService trackingService) {
        this.catalog = catalog;
        this.trackingService = trackingService;
    }

    @GetMapping("/")
    public String home(Model model) {
        addPricing(model);
        model.addAttribute("branches", catalog.activeBranches());
        return "public/home";
    }

    @GetMapping("/tracking")
    public String tracking(@RequestParam(required = false) String code, Model model) {
        model.addAttribute("code", code);
        trackingService.track(code).ifPresent(view -> model.addAttribute("tracking", view));
        return "public/tracking";
    }

    @GetMapping("/pricing")
    public String pricing(Model model) {
        addPricing(model);
        return "public/pricing";
    }

    @GetMapping("/branches")
    public String branches(@RequestParam(required = false) String keyword,
                           @RequestParam(required = false) Long provinceId,
                           @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("result", catalog.searchBranches(keyword, provinceId, true, page, 12));
        model.addAttribute("provinces", catalog.provinces());
        model.addAttribute("keyword", keyword);
        model.addAttribute("provinceId", provinceId);
        return "public/branches";
    }

    /** Đưa mỗi vai trò về đúng trang làm việc. */
    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserPrincipal me) {
        Role role = me.getRole();
        return "redirect:" + role.getHomePath();
    }

    private void addPricing(Model model) {
        model.addAttribute("provinces", catalog.provinces());
        model.addAttribute("packages", catalog.activePackages());
        model.addAttribute("rules", catalog.pricingRules());
    }
}

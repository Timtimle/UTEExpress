package vn.edu.ute.uteexpress.web;

import vn.edu.ute.uteexpress.dto.ProfileForm;
import vn.edu.ute.uteexpress.entity.User;
import vn.edu.ute.uteexpress.exception.BusinessException;
import vn.edu.ute.uteexpress.security.JwtCookies;
import vn.edu.ute.uteexpress.security.JwtService;
import vn.edu.ute.uteexpress.security.UserPrincipal;
import vn.edu.ute.uteexpress.service.CatalogService;
import vn.edu.ute.uteexpress.service.NotificationService;
import vn.edu.ute.uteexpress.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Hồ sơ, mật khẩu và thông báo, dùng chung cho mọi vai trò. */
@Controller
public class AccountController {

    private final UserService userService;
    private final CatalogService catalog;
    private final NotificationService notificationService;
    private final JwtService jwtService;
    private final JwtCookies cookies;

    public AccountController(UserService userService, CatalogService catalog, NotificationService notificationService,
                             JwtService jwtService, JwtCookies cookies) {
        this.userService = userService;
        this.catalog = catalog;
        this.notificationService = notificationService;
        this.jwtService = jwtService;
        this.cookies = cookies;
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserPrincipal me, Model model) {
        User user = userService.get(me.getId());
        ProfileForm form = new ProfileForm();
        form.setFullName(user.getFullName());
        form.setPhone(user.getPhone());
        form.setAddress(user.getAddress());
        form.setProvinceId(user.getProvince() == null ? null : user.getProvince().getId());
        model.addAttribute("form", form);
        return profileView(model);
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("form") ProfileForm form, BindingResult result,
                                @RequestParam(required = false) MultipartFile avatarFile,
                                @AuthenticationPrincipal UserPrincipal me, Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                userService.updateProfile(me.getId(), form, avatarFile);
                flash.addFlashAttribute("success", "Đã lưu hồ sơ");
                return "redirect:/profile";
            } catch (BusinessException ex) {
                model.addAttribute("error", ex.getMessage());
            }
        }
        model.addAttribute("errors", FormErrors.of(result));
        return profileView(model);
    }

    @PostMapping("/profile/password")
    public String changePassword(@RequestParam String currentPassword, @RequestParam String newPassword,
                                 @RequestParam String confirmPassword, @AuthenticationPrincipal UserPrincipal me,
                                 HttpServletResponse response, RedirectAttributes flash) {
        UserPrincipal updated = userService.changePassword(me.getId(), currentPassword, newPassword, confirmPassword);
        // Token cũ vừa bị vô hiệu nên cấp token mới cho phiên này
        response.addHeader(HttpHeaders.SET_COOKIE,
                cookies.create(jwtService.generate(updated), jwtService.getLifetime()).toString());
        flash.addFlashAttribute("success", "Đã đổi mật khẩu. Các thiết bị khác đã được đăng xuất.");
        return "redirect:/profile";
    }

    @GetMapping("/notifications")
    public String notifications(@RequestParam(defaultValue = "0") int page,
                                @AuthenticationPrincipal UserPrincipal me, Model model) {
        model.addAttribute("result", notificationService.list(me.getId(), page, 20));
        return "account/notifications";
    }

    @GetMapping("/notifications/{id}")
    public String openNotification(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal me) {
        return "redirect:" + BackLink.internalOr(notificationService.open(id, me.getId()), "/notifications");
    }

    @PostMapping("/notifications/read-all")
    public String readAll(@AuthenticationPrincipal UserPrincipal me) {
        notificationService.markAllSeen(me.getId());
        return "redirect:/notifications";
    }

    private String profileView(Model model) {
        model.addAttribute("provinces", catalog.provinces());
        return "account/profile";
    }
}

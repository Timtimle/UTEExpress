package vn.edu.ute.uteexpress.web;

import vn.edu.ute.uteexpress.dto.RegisterForm;
import vn.edu.ute.uteexpress.exception.BusinessException;
import vn.edu.ute.uteexpress.security.JwtCookies;
import vn.edu.ute.uteexpress.security.JwtService;
import vn.edu.ute.uteexpress.security.UserPrincipal;
import vn.edu.ute.uteexpress.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final JwtCookies cookies;

    public AuthController(AuthService authService, JwtService jwtService, JwtCookies cookies) {
        this.authService = authService;
        this.jwtService = jwtService;
        this.cookies = cookies;
    }

    // ----- Đăng nhập, đăng xuất -----

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String next,
                            @AuthenticationPrincipal UserPrincipal me, Model model) {
        if (me != null) {
            return "redirect:/dashboard";
        }
        model.addAttribute("next", next);
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password,
                        @RequestParam(required = false) String next,
                        HttpServletResponse response, Model model, RedirectAttributes flash) {
        try {
            AuthService.LoginResult result = authService.login(username, password);
            response.addHeader(HttpHeaders.SET_COOKIE,
                    cookies.create(result.token(), jwtService.getLifetime()).toString());
            return "redirect:" + BackLink.internalOr(next, "/dashboard");
        } catch (AuthService.NotActivatedException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
            if (username.contains("@")) {
                flash.addAttribute("email", username.trim());
            }
            return "redirect:/verify-otp";
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("username", username);
            model.addAttribute("next", next);
            return "auth/login";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpServletResponse response, RedirectAttributes flash) {
        response.addHeader(HttpHeaders.SET_COOKIE, cookies.clear().toString());
        flash.addFlashAttribute("success", "Bạn đã đăng xuất");
        return "redirect:/login";
    }

    // ----- Đăng ký, kích hoạt bằng OTP -----

    @GetMapping("/register")
    public String registerPage(@ModelAttribute("form") RegisterForm form) {
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult result,
                           Model model, RedirectAttributes flash) {
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Hai lần nhập mật khẩu không giống nhau");
        }
        if (!result.hasErrors()) {
            try {
                authService.register(form);
                flash.addFlashAttribute("success", "Đã gửi mã kích hoạt tới " + form.getEmail().trim());
                flash.addAttribute("email", form.getEmail().trim());
                return "redirect:/verify-otp";
            } catch (BusinessException ex) {
                model.addAttribute("error", ex.getMessage());
            }
        }
        model.addAttribute("errors", FormErrors.of(result));
        return "auth/register";
    }

    @GetMapping("/verify-otp")
    public String verifyPage(@RequestParam(required = false) String email, Model model) {
        model.addAttribute("email", email);
        return "auth/verify-otp";
    }

    @PostMapping("/verify-otp")
    public String verify(@RequestParam String email, @RequestParam String code, Model model, RedirectAttributes flash) {
        try {
            authService.activate(email, code);
            flash.addFlashAttribute("success", "Tài khoản đã được kích hoạt, mời bạn đăng nhập");
            return "redirect:/login";
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("email", email);
            return "auth/verify-otp";
        }
    }

    @PostMapping("/resend-otp")
    public String resend(@RequestParam String email, RedirectAttributes flash) {
        try {
            authService.resendActivation(email);
            flash.addFlashAttribute("success", "Đã gửi lại mã kích hoạt, hãy kiểm tra email");
        } catch (BusinessException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        flash.addAttribute("email", email);
        return "redirect:/verify-otp";
    }

    // ----- Quên mật khẩu -----

    @GetMapping("/forgot-password")
    public String forgotPage() {
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgot(@RequestParam String email, RedirectAttributes flash) {
        authService.forgotPassword(email);
        flash.addFlashAttribute("success", "Nếu email này có tài khoản, mã xác thực đã được gửi tới hộp thư");
        flash.addAttribute("email", email.trim());
        return "redirect:/reset-password";
    }

    @GetMapping("/reset-password")
    public String resetPage(@RequestParam(required = false) String email, Model model) {
        model.addAttribute("email", email);
        return "auth/reset-password";
    }

    @PostMapping("/reset-password")
    public String reset(@RequestParam String email, @RequestParam String code, @RequestParam String password,
                        @RequestParam String confirmPassword, Model model, RedirectAttributes flash) {
        try {
            if (!password.equals(confirmPassword)) {
                throw new BusinessException("Hai lần nhập mật khẩu không giống nhau");
            }
            authService.resetPassword(email, code, password);
            flash.addFlashAttribute("success", "Đã đặt lại mật khẩu, mời bạn đăng nhập");
            return "redirect:/login";
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("email", email);
            return "auth/reset-password";
        }
    }
}

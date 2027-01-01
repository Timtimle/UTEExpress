package vn.edu.ute.uteexpress.web;

import vn.edu.ute.uteexpress.security.UserPrincipal;
import vn.edu.ute.uteexpress.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Dữ liệu mọi trang JSP đều cần: người đăng nhập, số thông báo chưa đọc, menu đang mở. */
@ControllerAdvice(basePackages = "vn.edu.ute.uteexpress.web")
public class GlobalModelAdvice {

    private final NotificationService notificationService;

    public GlobalModelAdvice(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @ModelAttribute("me")
    public UserPrincipal me(@AuthenticationPrincipal UserPrincipal principal) {
        return principal;
    }

    @ModelAttribute("unseen")
    public long unseen(@AuthenticationPrincipal UserPrincipal principal) {
        return principal == null ? 0 : notificationService.countUnseen(principal.getId());
    }

    @ModelAttribute("path")
    public String path(HttpServletRequest request) {
        return request.getRequestURI().substring(request.getContextPath().length());
    }

    /** Chuỗi truy vấn hiện tại trừ tham số page, dùng cho thanh phân trang: "?keyword=an&". */
    @ModelAttribute("pageQuery")
    public String pageQuery(HttpServletRequest request) {
        StringBuilder query = new StringBuilder("?");
        if ("GET".equals(request.getMethod())) {
            request.getParameterMap().forEach((name, values) -> {
                if (!"page".equals(name)) {
                    for (String value : values) {
                        query.append(encode(name)).append('=').append(encode(value)).append('&');
                    }
                }
            });
        }
        return query.toString();
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}

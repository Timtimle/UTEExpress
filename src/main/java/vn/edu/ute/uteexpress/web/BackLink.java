package vn.edu.ute.uteexpress.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;

import java.net.URI;

/** Quay lại trang trước một cách an toàn: chỉ nhận đường dẫn nội bộ. */
public final class BackLink {

    private BackLink() {
    }

    /** Đường dẫn của trang vừa gửi form, hoặc fallback nếu không xác định được. */
    public static String of(HttpServletRequest request, String fallback) {
        String referer = request.getHeader(HttpHeaders.REFERER);
        if (referer == null) {
            return fallback;
        }
        try {
            URI uri = URI.create(referer);
            boolean sameHost = request.getServerName().equalsIgnoreCase(uri.getHost());
            String path = uri.getRawPath();
            if (!sameHost || path == null || !path.startsWith(request.getContextPath() + "/")) {
                return fallback;
            }
            String local = path.substring(request.getContextPath().length());
            return internalOr(uri.getRawQuery() == null ? local : local + "?" + uri.getRawQuery(), fallback);
        } catch (IllegalArgumentException ex) {
            return fallback;
        }
    }

    /** Chặn chuyển hướng ra trang ngoài qua tham số ?next=//evil.com */
    public static String internalOr(String path, String fallback) {
        boolean internal = path != null && path.startsWith("/") && !path.startsWith("//") && !path.contains("\\")
                && path.chars().noneMatch(Character::isISOControl);
        return internal ? path : fallback;
    }
}

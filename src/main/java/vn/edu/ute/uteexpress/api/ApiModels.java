package vn.edu.ute.uteexpress.api;

import vn.edu.ute.uteexpress.entity.Notification;
import vn.edu.ute.uteexpress.entity.Shipment;
import vn.edu.ute.uteexpress.security.UserPrincipal;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;

/** Cấu trúc JSON của REST API. Không trả thẳng entity để tránh lộ trường nội bộ. */
public final class ApiModels {

    private ApiModels() {
    }

    public record LoginRequest(@NotBlank(message = "Nhập tên đăng nhập") String username,
                               @NotBlank(message = "Nhập mật khẩu") String password) {
    }

    public record LoginResponse(String token, String tokenType, long expiresInSeconds, UserInfo user) {
    }

    public record UserInfo(Long id, String username, String fullName, String email, String role, Long branchId, String branchName) {
        public static UserInfo of(UserPrincipal u) {
            return new UserInfo(u.getId(), u.getUsername(), u.getFullName(), u.getEmail(), u.getRole().name(),
                    u.getBranchId(), u.getBranchName());
        }
    }

    public record Option(Long id, String name) {
    }

    public record ReasonRequest(@NotBlank(message = "Nhập lý do") String reason) {
    }

    public record PageResponse<T>(List<T> items, int page, int size, long totalItems, int totalPages) {
        public static <E, T> PageResponse<T> of(Page<E> page, Function<E, T> mapper) {
            return new PageResponse<>(page.getContent().stream().map(mapper).toList(), page.getNumber(), page.getSize(),
                    page.getTotalElements(), page.getTotalPages());
        }
    }

    public record NotificationInfo(Long id, String title, String content, String link, boolean seen, LocalDateTime createdAt) {
        public static NotificationInfo of(Notification n) {
            return new NotificationInfo(n.getId(), n.getTitle(), n.getContent(), n.getLink(), n.isSeen(), n.getCreatedAt());
        }
    }

    public record ShipmentInfo(Long id, String trackingCode, String status, String statusLabel,
                               String senderName, String senderPhone, String senderAddress, String senderProvince,
                               String receiverName, String receiverPhone, String receiverAddress, String receiverProvince,
                               String goodsName, int weight, String servicePackage, long totalFee, String feePayer,
                               long codAmount, String codStatus, long amountToCollect, int deliveryAttempts,
                               LocalDate expectedDeliveryDate, LocalDateTime createdAt, LocalDateTime deliveredAt) {
        public static ShipmentInfo of(Shipment s) {
            return new ShipmentInfo(s.getId(), s.getTrackingCode(), s.getStatus().name(), s.getStatus().getLabel(),
                    s.getSenderName(), s.getSenderPhone(), s.getSenderAddress(), s.getSenderProvince().getName(),
                    s.getReceiverName(), s.getReceiverPhone(), s.getReceiverAddress(), s.getReceiverProvince().getName(),
                    s.getGoodsName(), s.getWeight(), s.getServicePackage().getName(), s.getTotalFee(), s.getFeePayer().name(),
                    s.getCodAmount(), s.getCodStatus().name(), s.getAmountToCollect(), s.getDeliveryAttempts(),
                    s.getExpectedDeliveryDate(), s.getCreatedAt(), s.getDeliveredAt());
        }
    }
}

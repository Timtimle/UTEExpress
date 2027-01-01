package vn.edu.ute.uteexpress.util;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Hàm định dạng dùng trong JSP qua taglib "u" (WEB-INF/tlds/ute.tld) và trong Java. */
public final class ViewUtils {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private ViewUtils() {
    }

    /** 14:05 30/12/2026 */
    public static String dt(LocalDateTime value) {
        return value == null ? "" : value.format(DATE_TIME);
    }

    /** 30/12/2026 */
    public static String date(LocalDate value) {
        return value == null ? "" : value.format(DATE);
    }

    /** 1250000 thành 1.250.000 */
    public static String num(Long value) {
        return value == null ? "0" : String.format("%,d", value).replace(',', '.');
    }

    /** 1250000 thành 1.250.000 đ */
    public static String money(Long value) {
        return num(value) + " đ";
    }

    /** 1500 thành 1,5 kg; 300 thành 300 g */
    public static String weight(Integer gram) {
        if (gram == null) {
            return "";
        }
        if (gram < 1000) {
            return gram + " g";
        }
        String kg = java.math.BigDecimal.valueOf(gram, 3).stripTrailingZeros().toPlainString();
        return kg.replace('.', ',') + " kg";
    }

    /** "5 phút trước", quá một tuần thì hiện ngày. */
    public static String ago(LocalDateTime value) {
        if (value == null) {
            return "";
        }
        long minutes = Duration.between(value, LocalDateTime.now()).toMinutes();
        if (minutes < 1) {
            return "Vừa xong";
        }
        if (minutes < 60) {
            return minutes + " phút trước";
        }
        if (minutes < 60 * 24) {
            return minutes / 60 + " giờ trước";
        }
        if (minutes < 60 * 24 * 7) {
            return minutes / (60 * 24) + " ngày trước";
        }
        return dt(value);
    }

    /** "Nguyễn Văn An" thành "N*** V*** An" */
    public static String maskName(String name) {
        if (name == null || name.isBlank()) {
            return "";
        }
        String[] words = name.trim().split("\\s+");
        StringBuilder masked = new StringBuilder();
        for (int i = 0; i < words.length - 1; i++) {
            masked.append(words[i].charAt(0)).append("*** ");
        }
        return masked.append(words[words.length - 1]).toString();
    }
}

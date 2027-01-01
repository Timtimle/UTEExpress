package vn.edu.ute.uteexpress.dto;

import vn.edu.ute.uteexpress.enums.CodStatus;
import vn.edu.ute.uteexpress.enums.ShipmentStatus;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Điều kiện lọc danh sách vận đơn; trường null nghĩa là không lọc. */
public class ShipmentFilter {

    // Người dùng nhập trên giao diện
    private String keyword;
    private ShipmentStatus status;
    private CodStatus codStatus;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate from;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate to;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public ShipmentStatus getStatus() {
        return status;
    }

    public void setStatus(ShipmentStatus status) {
        this.status = status;
    }

    public CodStatus getCodStatus() {
        return codStatus;
    }

    public void setCodStatus(CodStatus codStatus) {
        this.codStatus = codStatus;
    }

    public LocalDate getFrom() {
        return from;
    }

    public void setFrom(LocalDate from) {
        this.from = from;
    }

    public LocalDate getTo() {
        return to;
    }

    public void setTo(LocalDate to) {
        this.to = to;
    }
}

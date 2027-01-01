package vn.edu.ute.uteexpress.dto;

import vn.edu.ute.uteexpress.entity.Voucher;
import vn.edu.ute.uteexpress.enums.DiscountType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class VoucherForm {

    private Long id;

    @NotBlank(message = "Nhập mã giảm giá")
    @Pattern(regexp = "[a-zA-Z0-9]{3,30}", message = "Từ 3 đến 30 ký tự, chỉ gồm chữ không dấu và số")
    private String code;

    @Size(max = 255, message = "Tối đa 255 ký tự")
    private String description;

    @NotNull(message = "Chọn kiểu giảm")
    private DiscountType discountType = DiscountType.PERCENT;

    @NotNull(message = "Nhập mức giảm")
    @Min(value = 1, message = "Mức giảm phải lớn hơn 0")
    private Long discountValue;

    @Min(value = 0, message = "Không được âm")
    private Long maxDiscount = 0L;

    @Min(value = 0, message = "Không được âm")
    private Long minFee = 0L;

    @NotNull(message = "Chọn ngày bắt đầu")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @NotNull(message = "Chọn ngày kết thúc")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    @NotNull(message = "Nhập số lượng")
    @Min(value = 1, message = "Số lượng phải lớn hơn 0")
    private Integer quantity;

    private boolean active = true;

    public static VoucherForm of(Voucher v) {
        VoucherForm form = new VoucherForm();
        form.id = v.getId();
        form.code = v.getCode();
        form.description = v.getDescription();
        form.discountType = v.getDiscountType();
        form.discountValue = v.getDiscountValue();
        form.maxDiscount = v.getMaxDiscount();
        form.minFee = v.getMinFee();
        form.startDate = v.getStartDate();
        form.endDate = v.getEndDate();
        form.quantity = v.getQuantity();
        form.active = v.isActive();
        return form;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDiscountType(DiscountType discountType) {
        this.discountType = discountType;
    }

    public void setDiscountValue(Long discountValue) {
        this.discountValue = discountValue;
    }

    public void setMaxDiscount(Long maxDiscount) {
        this.maxDiscount = maxDiscount;
    }

    public void setMinFee(Long minFee) {
        this.minFee = minFee;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public DiscountType getDiscountType() {
        return discountType;
    }

    public Long getDiscountValue() {
        return discountValue;
    }

    public Long getMaxDiscount() {
        return maxDiscount;
    }

    public Long getMinFee() {
        return minFee;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public boolean isActive() {
        return active;
    }
}

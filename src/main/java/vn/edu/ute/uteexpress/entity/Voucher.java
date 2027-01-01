package vn.edu.ute.uteexpress.entity;

import vn.edu.ute.uteexpress.enums.DiscountType;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;

/** Mã giảm cước. */
@Entity
@Table(name = "vouchers")
public class Voucher extends BaseEntity {

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(length = 255)
    private String description;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "discount_type", nullable = false, length = 20)
    private DiscountType discountType = DiscountType.PERCENT;

    /** Phần trăm hoặc số tiền, tùy discountType. */
    @Column(name = "discount_value", nullable = false)
    private long discountValue;

    /** Mức giảm tối đa khi giảm theo phần trăm; 0 là không giới hạn. */
    @Column(name = "max_discount", nullable = false)
    private long maxDiscount;

    /** Cước tối thiểu để được áp dụng. */
    @Column(name = "min_fee", nullable = false)
    private long minFee;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "used_count", nullable = false)
    private int usedCount;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    public boolean isUsable(LocalDate today) {
        return active && usedCount < quantity && !today.isBefore(startDate) && !today.isAfter(endDate);
    }

    /** Số tiền được giảm trên mức cước cho trước (không vượt quá chính mức cước đó). */
    public long discountFor(long fee) {
        if (fee < minFee) {
            return 0;
        }
        long discount = discountValue;
        if (discountType == DiscountType.PERCENT) {
            discount = fee * discountValue / 100;
            if (maxDiscount > 0) {
                discount = Math.min(discount, maxDiscount);
            }
        }
        return Math.min(discount, fee);
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public DiscountType getDiscountType() {
        return discountType;
    }

    public void setDiscountType(DiscountType discountType) {
        this.discountType = discountType;
    }

    public long getDiscountValue() {
        return discountValue;
    }

    public void setDiscountValue(long discountValue) {
        this.discountValue = discountValue;
    }

    public long getMaxDiscount() {
        return maxDiscount;
    }

    public void setMaxDiscount(long maxDiscount) {
        this.maxDiscount = maxDiscount;
    }

    public long getMinFee() {
        return minFee;
    }

    public void setMinFee(long minFee) {
        this.minFee = minFee;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getUsedCount() {
        return usedCount;
    }

    public void setUsedCount(int usedCount) {
        this.usedCount = usedCount;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}

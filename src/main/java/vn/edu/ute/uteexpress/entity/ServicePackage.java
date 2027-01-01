package vn.edu.ute.uteexpress.entity;

import vn.edu.ute.uteexpress.enums.Zone;
import jakarta.persistence.*;

import java.math.BigDecimal;

/** Gói dịch vụ: tiết kiệm, nhanh, hỏa tốc. */
@Entity
@Table(name = "service_packages")
public class ServicePackage extends BaseEntity {

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 255)
    private String description;

    /** Hệ số nhân với cước cơ bản, ví dụ 1.30 */
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal multiplier = BigDecimal.ONE;

    @Column(name = "inner_days", nullable = false)
    private int innerDays;

    @Column(name = "intra_days", nullable = false)
    private int intraDays;

    @Column(name = "inter_days", nullable = false)
    private int interDays;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    /** Số ngày giao dự kiến theo vùng cước. */
    public int daysFor(Zone zone) {
        return switch (zone) {
            case INNER_PROVINCE -> innerDays;
            case INTRA_REGION -> intraDays;
            case INTER_REGION -> interDays;
        };
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getMultiplier() {
        return multiplier;
    }

    public void setMultiplier(BigDecimal multiplier) {
        this.multiplier = multiplier;
    }

    public int getInnerDays() {
        return innerDays;
    }

    public void setInnerDays(int innerDays) {
        this.innerDays = innerDays;
    }

    public int getIntraDays() {
        return intraDays;
    }

    public void setIntraDays(int intraDays) {
        this.intraDays = intraDays;
    }

    public int getInterDays() {
        return interDays;
    }

    public void setInterDays(int interDays) {
        this.interDays = interDays;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}

package vn.edu.ute.uteexpress.dto;

import vn.edu.ute.uteexpress.entity.ServicePackage;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class PackageForm {

    private Long id;

    @NotBlank(message = "Nhập mã gói")
    @Size(max = 20, message = "Tối đa 20 ký tự")
    private String code;

    @NotBlank(message = "Nhập tên gói")
    @Size(max = 100, message = "Tối đa 100 ký tự")
    private String name;

    @Size(max = 255, message = "Tối đa 255 ký tự")
    private String description;

    @NotNull(message = "Nhập hệ số cước")
    @DecimalMin(value = "0.10", message = "Hệ số từ 0,10 đến 10")
    @DecimalMax(value = "10.00", message = "Hệ số từ 0,10 đến 10")
    private BigDecimal multiplier = BigDecimal.ONE;

    @NotNull(message = "Nhập số ngày")
    @Min(value = 0, message = "Số ngày không được âm")
    @Max(value = 30, message = "Tối đa 30 ngày")
    private Integer innerDays;

    @NotNull(message = "Nhập số ngày")
    @Min(value = 0, message = "Số ngày không được âm")
    @Max(value = 30, message = "Tối đa 30 ngày")
    private Integer intraDays;

    @NotNull(message = "Nhập số ngày")
    @Min(value = 0, message = "Số ngày không được âm")
    @Max(value = 30, message = "Tối đa 30 ngày")
    private Integer interDays;

    private boolean active = true;

    public static PackageForm of(ServicePackage p) {
        PackageForm form = new PackageForm();
        form.id = p.getId();
        form.code = p.getCode();
        form.name = p.getName();
        form.description = p.getDescription();
        form.multiplier = p.getMultiplier();
        form.innerDays = p.getInnerDays();
        form.intraDays = p.getIntraDays();
        form.interDays = p.getInterDays();
        form.active = p.isActive();
        return form;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setMultiplier(BigDecimal multiplier) {
        this.multiplier = multiplier;
    }

    public void setInnerDays(Integer innerDays) {
        this.innerDays = innerDays;
    }

    public void setIntraDays(Integer intraDays) {
        this.intraDays = intraDays;
    }

    public void setInterDays(Integer interDays) {
        this.interDays = interDays;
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

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getMultiplier() {
        return multiplier;
    }

    public Integer getInnerDays() {
        return innerDays;
    }

    public Integer getIntraDays() {
        return intraDays;
    }

    public Integer getInterDays() {
        return interDays;
    }

    public boolean isActive() {
        return active;
    }
}

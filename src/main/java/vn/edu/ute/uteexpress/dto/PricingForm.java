package vn.edu.ute.uteexpress.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class PricingForm {

    @NotNull(message = "Nhập cước cơ bản")
    @Min(value = 0, message = "Cước không được âm")
    private Long baseFee;

    @NotNull(message = "Nhập khối lượng cơ bản")
    @Min(value = 1, message = "Khối lượng phải lớn hơn 0")
    @Max(value = 50000, message = "Khối lượng tối đa 50.000 gram")
    private Integer baseWeight;

    @NotNull(message = "Nhập phụ thu")
    @Min(value = 0, message = "Phụ thu không được âm")
    private Long extraFee;

    public Long getBaseFee() {
        return baseFee;
    }

    public void setBaseFee(Long baseFee) {
        this.baseFee = baseFee;
    }

    public Integer getBaseWeight() {
        return baseWeight;
    }

    public void setBaseWeight(Integer baseWeight) {
        this.baseWeight = baseWeight;
    }

    public Long getExtraFee() {
        return extraFee;
    }

    public void setExtraFee(Long extraFee) {
        this.extraFee = extraFee;
    }
}

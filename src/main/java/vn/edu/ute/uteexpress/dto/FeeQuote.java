package vn.edu.ute.uteexpress.dto;

import vn.edu.ute.uteexpress.entity.Voucher;
import vn.edu.ute.uteexpress.enums.Zone;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDate;

/** Kết quả tính cước, đơn vị đồng. */
public class FeeQuote {

    private Zone zone;
    /** Khối lượng tính cước: số lớn hơn giữa khối lượng thực và khối lượng quy đổi. */
    private int chargeableWeight;
    private long shippingFee;
    private long insuranceFee;
    private long codFee;
    private long discount;
    private LocalDate expectedDate;

    @JsonIgnore
    private Voucher voucher;

    public String getZoneLabel() {
        return zone == null ? "" : zone.getLabel();
    }

    public long getTotalFee() {
        return shippingFee + insuranceFee + codFee - discount;
    }

    public Zone getZone() {
        return zone;
    }

    public void setZone(Zone zone) {
        this.zone = zone;
    }

    public int getChargeableWeight() {
        return chargeableWeight;
    }

    public void setChargeableWeight(int chargeableWeight) {
        this.chargeableWeight = chargeableWeight;
    }

    public long getShippingFee() {
        return shippingFee;
    }

    public void setShippingFee(long shippingFee) {
        this.shippingFee = shippingFee;
    }

    public long getInsuranceFee() {
        return insuranceFee;
    }

    public void setInsuranceFee(long insuranceFee) {
        this.insuranceFee = insuranceFee;
    }

    public long getCodFee() {
        return codFee;
    }

    public void setCodFee(long codFee) {
        this.codFee = codFee;
    }

    public long getDiscount() {
        return discount;
    }

    public void setDiscount(long discount) {
        this.discount = discount;
    }

    public LocalDate getExpectedDate() {
        return expectedDate;
    }

    public void setExpectedDate(LocalDate expectedDate) {
        this.expectedDate = expectedDate;
    }

    public Voucher getVoucher() {
        return voucher;
    }

    public void setVoucher(Voucher voucher) {
        this.voucher = voucher;
    }
}

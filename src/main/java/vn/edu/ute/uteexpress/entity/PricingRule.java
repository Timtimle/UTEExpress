package vn.edu.ute.uteexpress.entity;

import vn.edu.ute.uteexpress.enums.Zone;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Bảng giá cước theo vùng. Đơn vị tiền: đồng; khối lượng: gram. */
@Entity
@Table(name = "pricing_rules")
public class PricingRule extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, unique = true, length = 20)
    private Zone zone;

    /** Cước cho phần khối lượng đầu tiên. */
    @Column(name = "base_fee", nullable = false)
    private long baseFee;

    /** Khối lượng đã gồm trong cước cơ bản. */
    @Column(name = "base_weight", nullable = false)
    private int baseWeight;

    /** Phụ thu cho mỗi 500 gram tiếp theo. */
    @Column(name = "extra_fee", nullable = false)
    private long extraFee;

    public Zone getZone() {
        return zone;
    }

    public void setZone(Zone zone) {
        this.zone = zone;
    }

    public long getBaseFee() {
        return baseFee;
    }

    public void setBaseFee(long baseFee) {
        this.baseFee = baseFee;
    }

    public int getBaseWeight() {
        return baseWeight;
    }

    public void setBaseWeight(int baseWeight) {
        this.baseWeight = baseWeight;
    }

    public long getExtraFee() {
        return extraFee;
    }

    public void setExtraFee(long extraFee) {
        this.extraFee = extraFee;
    }
}

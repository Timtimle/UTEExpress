package vn.edu.ute.uteexpress.entity;

import vn.edu.ute.uteexpress.enums.CodStatus;
import vn.edu.ute.uteexpress.enums.FeePayer;
import vn.edu.ute.uteexpress.enums.GoodsType;
import vn.edu.ute.uteexpress.enums.ShipmentStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Vận đơn, trung tâm của hệ thống. */
@Entity
@Table(name = "shipments", indexes = {
        @Index(name = "idx_shipment_status", columnList = "status"),
        @Index(name = "idx_shipment_sender", columnList = "sender_id"),
        @Index(name = "idx_shipment_created", columnList = "created_at")
})
public class Shipment extends BaseEntity {

    @Column(name = "tracking_code", nullable = false, unique = true, length = 20)
    private String trackingCode;

    /** Khóa lạc quan: hai người cùng sửa một vận đơn thì người sau nhận lỗi thay vì ghi đè. */
    @Version
    @Column(nullable = false)
    private long version;

    // ----- Người gửi -----
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    @Column(name = "sender_name", nullable = false, length = 100)
    private String senderName;

    @Column(name = "sender_phone", nullable = false, length = 20)
    private String senderPhone;

    @Column(name = "sender_address", nullable = false, length = 255)
    private String senderAddress;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sender_province_id", nullable = false)
    private Province senderProvince;

    // ----- Người nhận -----
    @Column(name = "receiver_name", nullable = false, length = 100)
    private String receiverName;

    @Column(name = "receiver_phone", nullable = false, length = 20)
    private String receiverPhone;

    @Column(name = "receiver_address", nullable = false, length = 255)
    private String receiverAddress;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receiver_province_id", nullable = false)
    private Province receiverProvince;

    // ----- Hàng hóa -----
    @Column(name = "goods_name", nullable = false, length = 150)
    private String goodsName;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "goods_type", nullable = false, length = 20)
    private GoodsType goodsType = GoodsType.OTHER;

    /** Khối lượng thực, gram. */
    @Column(nullable = false)
    private int weight;

    /** Kích thước, cm. 0 nếu khách không khai báo. */
    @Column(name = "length_cm", nullable = false)
    private int lengthCm;

    @Column(name = "width_cm", nullable = false)
    private int widthCm;

    @Column(name = "height_cm", nullable = false)
    private int heightCm;

    @Column(name = "declared_value", nullable = false)
    private long declaredValue;

    @Column(length = 500)
    private String note;

    // ----- Cước phí (đồng) -----
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_package_id", nullable = false)
    private ServicePackage servicePackage;

    @Column(name = "shipping_fee", nullable = false)
    private long shippingFee;

    @Column(name = "insurance_fee", nullable = false)
    private long insuranceFee;

    @Column(name = "cod_fee", nullable = false)
    private long codFee;

    @Column(name = "discount", nullable = false)
    private long discount;

    @Column(name = "total_fee", nullable = false)
    private long totalFee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "voucher_id")
    private Voucher voucher;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "fee_payer", nullable = false, length = 20)
    private FeePayer feePayer = FeePayer.SENDER;

    @Column(name = "fee_paid", nullable = false)
    private boolean feePaid;

    // ----- COD -----
    @Column(name = "cod_amount", nullable = false)
    private long codAmount;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "cod_status", nullable = false, length = 20)
    private CodStatus codStatus = CodStatus.NONE;

    @Column(name = "cod_paid_at")
    private LocalDateTime codPaidAt;

    // ----- Vận hành -----
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 30)
    private ShipmentStatus status = ShipmentStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "origin_branch_id", nullable = false)
    private Branch originBranch;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_branch_id", nullable = false)
    private Branch destinationBranch;

    /** Bưu cục đang giữ hàng; null khi hàng còn ở người gửi, đang trên xe hoặc đã giao. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_branch_id")
    private Branch currentBranch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pickup_shipper_id")
    private User pickupShipper;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_shipper_id")
    private User deliveryShipper;

    @Column(name = "delivery_attempts", nullable = false)
    private int deliveryAttempts;

    @Column(name = "fail_reason", length = 255)
    private String failReason;

    /** Tên tệp ảnh xác nhận giao hàng, lưu trong thư mục uploads/proofs. */
    @Column(name = "proof_image", length = 255)
    private String proofImage;

    @Column(name = "expected_delivery_date")
    private LocalDate expectedDeliveryDate;

    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;

    /** Số tiền shipper phải thu của người nhận khi giao. */
    public long getAmountToCollect() {
        return codAmount + (feePayer == FeePayer.RECEIVER ? totalFee : 0);
    }

    /** Đã quá ngày hẹn mà chưa kết thúc. */
    public boolean isOverdue() {
        return !status.isFinished() && expectedDeliveryDate != null
                && LocalDate.now().isAfter(expectedDeliveryDate);
    }

    public String getTrackingCode() {
        return trackingCode;
    }

    public void setTrackingCode(String trackingCode) {
        this.trackingCode = trackingCode;
    }

    public long getVersion() {
        return version;
    }

    public void setVersion(long version) {
        this.version = version;
    }

    public User getSender() {
        return sender;
    }

    public void setSender(User sender) {
        this.sender = sender;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getSenderPhone() {
        return senderPhone;
    }

    public void setSenderPhone(String senderPhone) {
        this.senderPhone = senderPhone;
    }

    public String getSenderAddress() {
        return senderAddress;
    }

    public void setSenderAddress(String senderAddress) {
        this.senderAddress = senderAddress;
    }

    public Province getSenderProvince() {
        return senderProvince;
    }

    public void setSenderProvince(Province senderProvince) {
        this.senderProvince = senderProvince;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getReceiverPhone() {
        return receiverPhone;
    }

    public void setReceiverPhone(String receiverPhone) {
        this.receiverPhone = receiverPhone;
    }

    public String getReceiverAddress() {
        return receiverAddress;
    }

    public void setReceiverAddress(String receiverAddress) {
        this.receiverAddress = receiverAddress;
    }

    public Province getReceiverProvince() {
        return receiverProvince;
    }

    public void setReceiverProvince(Province receiverProvince) {
        this.receiverProvince = receiverProvince;
    }

    public String getGoodsName() {
        return goodsName;
    }

    public void setGoodsName(String goodsName) {
        this.goodsName = goodsName;
    }

    public GoodsType getGoodsType() {
        return goodsType;
    }

    public void setGoodsType(GoodsType goodsType) {
        this.goodsType = goodsType;
    }

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }

    public int getLengthCm() {
        return lengthCm;
    }

    public void setLengthCm(int lengthCm) {
        this.lengthCm = lengthCm;
    }

    public int getWidthCm() {
        return widthCm;
    }

    public void setWidthCm(int widthCm) {
        this.widthCm = widthCm;
    }

    public int getHeightCm() {
        return heightCm;
    }

    public void setHeightCm(int heightCm) {
        this.heightCm = heightCm;
    }

    public long getDeclaredValue() {
        return declaredValue;
    }

    public void setDeclaredValue(long declaredValue) {
        this.declaredValue = declaredValue;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public ServicePackage getServicePackage() {
        return servicePackage;
    }

    public void setServicePackage(ServicePackage servicePackage) {
        this.servicePackage = servicePackage;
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

    public long getTotalFee() {
        return totalFee;
    }

    public void setTotalFee(long totalFee) {
        this.totalFee = totalFee;
    }

    public Voucher getVoucher() {
        return voucher;
    }

    public void setVoucher(Voucher voucher) {
        this.voucher = voucher;
    }

    public FeePayer getFeePayer() {
        return feePayer;
    }

    public void setFeePayer(FeePayer feePayer) {
        this.feePayer = feePayer;
    }

    public boolean isFeePaid() {
        return feePaid;
    }

    public void setFeePaid(boolean feePaid) {
        this.feePaid = feePaid;
    }

    public long getCodAmount() {
        return codAmount;
    }

    public void setCodAmount(long codAmount) {
        this.codAmount = codAmount;
    }

    public CodStatus getCodStatus() {
        return codStatus;
    }

    public void setCodStatus(CodStatus codStatus) {
        this.codStatus = codStatus;
    }

    public LocalDateTime getCodPaidAt() {
        return codPaidAt;
    }

    public void setCodPaidAt(LocalDateTime codPaidAt) {
        this.codPaidAt = codPaidAt;
    }

    public ShipmentStatus getStatus() {
        return status;
    }

    public void setStatus(ShipmentStatus status) {
        this.status = status;
    }

    public Branch getOriginBranch() {
        return originBranch;
    }

    public void setOriginBranch(Branch originBranch) {
        this.originBranch = originBranch;
    }

    public Branch getDestinationBranch() {
        return destinationBranch;
    }

    public void setDestinationBranch(Branch destinationBranch) {
        this.destinationBranch = destinationBranch;
    }

    public Branch getCurrentBranch() {
        return currentBranch;
    }

    public void setCurrentBranch(Branch currentBranch) {
        this.currentBranch = currentBranch;
    }

    public User getPickupShipper() {
        return pickupShipper;
    }

    public void setPickupShipper(User pickupShipper) {
        this.pickupShipper = pickupShipper;
    }

    public User getDeliveryShipper() {
        return deliveryShipper;
    }

    public void setDeliveryShipper(User deliveryShipper) {
        this.deliveryShipper = deliveryShipper;
    }

    public int getDeliveryAttempts() {
        return deliveryAttempts;
    }

    public void setDeliveryAttempts(int deliveryAttempts) {
        this.deliveryAttempts = deliveryAttempts;
    }

    public String getFailReason() {
        return failReason;
    }

    public void setFailReason(String failReason) {
        this.failReason = failReason;
    }

    public String getProofImage() {
        return proofImage;
    }

    public void setProofImage(String proofImage) {
        this.proofImage = proofImage;
    }

    public LocalDate getExpectedDeliveryDate() {
        return expectedDeliveryDate;
    }

    public void setExpectedDeliveryDate(LocalDate expectedDeliveryDate) {
        this.expectedDeliveryDate = expectedDeliveryDate;
    }

    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }

    public void setDeliveredAt(LocalDateTime deliveredAt) {
        this.deliveredAt = deliveredAt;
    }
}

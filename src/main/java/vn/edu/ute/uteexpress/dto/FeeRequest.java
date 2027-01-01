package vn.edu.ute.uteexpress.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Dữ liệu cần để tính cước. Các ô để trống được hiểu là 0. */
public class FeeRequest {

    @NotNull(message = "Chọn tỉnh, thành phố gửi")
    private Long senderProvinceId;

    @NotNull(message = "Chọn tỉnh, thành phố nhận")
    private Long receiverProvinceId;

    @NotNull(message = "Chọn gói dịch vụ")
    private Long servicePackageId;

    @NotNull(message = "Nhập khối lượng")
    @Min(value = 1, message = "Khối lượng phải lớn hơn 0")
    @Max(value = 50000, message = "Khối lượng tối đa 50.000 gram")
    private Integer weight;

    @Min(value = 0, message = "Kích thước không được âm")
    @Max(value = 200, message = "Mỗi cạnh tối đa 200 cm")
    private Integer lengthCm;

    @Min(value = 0, message = "Kích thước không được âm")
    @Max(value = 200, message = "Mỗi cạnh tối đa 200 cm")
    private Integer widthCm;

    @Min(value = 0, message = "Kích thước không được âm")
    @Max(value = 200, message = "Mỗi cạnh tối đa 200 cm")
    private Integer heightCm;

    @Min(value = 0, message = "Tiền thu hộ không được âm")
    @Max(value = 50000000, message = "Tiền thu hộ tối đa 50.000.000 đ")
    private Long codAmount;

    @Min(value = 0, message = "Giá trị hàng không được âm")
    @Max(value = 100000000, message = "Giá trị khai báo tối đa 100.000.000 đ")
    private Long declaredValue;

    private String voucherCode;

    public Long getSenderProvinceId() {
        return senderProvinceId;
    }

    public void setSenderProvinceId(Long senderProvinceId) {
        this.senderProvinceId = senderProvinceId;
    }

    public Long getReceiverProvinceId() {
        return receiverProvinceId;
    }

    public void setReceiverProvinceId(Long receiverProvinceId) {
        this.receiverProvinceId = receiverProvinceId;
    }

    public Long getServicePackageId() {
        return servicePackageId;
    }

    public void setServicePackageId(Long servicePackageId) {
        this.servicePackageId = servicePackageId;
    }

    public Integer getWeight() {
        return weight;
    }

    public void setWeight(Integer weight) {
        this.weight = weight;
    }

    public Integer getLengthCm() {
        return lengthCm;
    }

    public void setLengthCm(Integer lengthCm) {
        this.lengthCm = lengthCm;
    }

    public Integer getWidthCm() {
        return widthCm;
    }

    public void setWidthCm(Integer widthCm) {
        this.widthCm = widthCm;
    }

    public Integer getHeightCm() {
        return heightCm;
    }

    public void setHeightCm(Integer heightCm) {
        this.heightCm = heightCm;
    }

    public Long getCodAmount() {
        return codAmount;
    }

    public void setCodAmount(Long codAmount) {
        this.codAmount = codAmount;
    }

    public Long getDeclaredValue() {
        return declaredValue;
    }

    public void setDeclaredValue(Long declaredValue) {
        this.declaredValue = declaredValue;
    }

    public String getVoucherCode() {
        return voucherCode;
    }

    public void setVoucherCode(String voucherCode) {
        this.voucherCode = voucherCode;
    }
}

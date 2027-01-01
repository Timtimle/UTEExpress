package vn.edu.ute.uteexpress.dto;

import vn.edu.ute.uteexpress.entity.Shipment;
import vn.edu.ute.uteexpress.enums.FeePayer;
import vn.edu.ute.uteexpress.enums.GoodsType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Form tạo vận đơn, gồm toàn bộ dữ liệu tính cước cộng thông tin liên hệ. */
public class ShipmentForm extends FeeRequest {

    @NotBlank(message = "Nhập tên người gửi")
    @Size(max = 100, message = "Tối đa 100 ký tự")
    private String senderName;

    @NotBlank(message = "Nhập số điện thoại người gửi")
    @Pattern(regexp = "^$|0\\d{9}", message = "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0")
    private String senderPhone;

    @NotBlank(message = "Nhập địa chỉ lấy hàng")
    @Size(max = 255, message = "Tối đa 255 ký tự")
    private String senderAddress;

    @NotBlank(message = "Nhập tên người nhận")
    @Size(max = 100, message = "Tối đa 100 ký tự")
    private String receiverName;

    @NotBlank(message = "Nhập số điện thoại người nhận")
    @Pattern(regexp = "^$|0\\d{9}", message = "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0")
    private String receiverPhone;

    @NotBlank(message = "Nhập địa chỉ giao hàng")
    @Size(max = 255, message = "Tối đa 255 ký tự")
    private String receiverAddress;

    @NotBlank(message = "Nhập nội dung hàng")
    @Size(max = 150, message = "Tối đa 150 ký tự")
    private String goodsName;

    @NotNull(message = "Chọn loại hàng")
    private GoodsType goodsType;

    @NotNull(message = "Chọn bên trả cước")
    private FeePayer feePayer = FeePayer.SENDER;

    @Size(max = 500, message = "Tối đa 500 ký tự")
    private String note;

    /** Điền sẵn form từ một vận đơn cũ. */
    public static ShipmentForm copyOf(Shipment s) {
        ShipmentForm form = new ShipmentForm();
        form.setSenderName(s.getSenderName());
        form.setSenderPhone(s.getSenderPhone());
        form.setSenderAddress(s.getSenderAddress());
        form.setSenderProvinceId(s.getSenderProvince().getId());
        form.setReceiverName(s.getReceiverName());
        form.setReceiverPhone(s.getReceiverPhone());
        form.setReceiverAddress(s.getReceiverAddress());
        form.setReceiverProvinceId(s.getReceiverProvince().getId());
        form.setGoodsName(s.getGoodsName());
        form.setGoodsType(s.getGoodsType());
        form.setWeight(s.getWeight());
        form.setLengthCm(s.getLengthCm());
        form.setWidthCm(s.getWidthCm());
        form.setHeightCm(s.getHeightCm());
        form.setDeclaredValue(s.getDeclaredValue());
        form.setCodAmount(s.getCodAmount());
        form.setServicePackageId(s.getServicePackage().getId());
        form.setFeePayer(s.getFeePayer());
        form.setNote(s.getNote());
        return form;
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

    public FeePayer getFeePayer() {
        return feePayer;
    }

    public void setFeePayer(FeePayer feePayer) {
        this.feePayer = feePayer;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}

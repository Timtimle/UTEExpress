package vn.edu.ute.uteexpress.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

public class TripForm {

    @NotNull(message = "Chọn bưu cục đến")
    private Long toBranchId;

    @NotBlank(message = "Nhập biển số xe")
    @Size(max = 20, message = "Tối đa 20 ký tự")
    private String vehiclePlate;

    @NotBlank(message = "Nhập tên tài xế")
    @Size(max = 100, message = "Tối đa 100 ký tự")
    private String driverName;

    @Size(max = 20, message = "Tối đa 20 ký tự")
    private String driverPhone;

    @NotEmpty(message = "Chọn ít nhất một vận đơn để xuất bến")
    private List<Long> shipmentIds = new ArrayList<>();

    public Long getToBranchId() {
        return toBranchId;
    }

    public void setToBranchId(Long toBranchId) {
        this.toBranchId = toBranchId;
    }

    public String getVehiclePlate() {
        return vehiclePlate;
    }

    public void setVehiclePlate(String vehiclePlate) {
        this.vehiclePlate = vehiclePlate;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public String getDriverPhone() {
        return driverPhone;
    }

    public void setDriverPhone(String driverPhone) {
        this.driverPhone = driverPhone;
    }

    public List<Long> getShipmentIds() {
        return shipmentIds;
    }

    public void setShipmentIds(List<Long> shipmentIds) {
        this.shipmentIds = shipmentIds;
    }
}

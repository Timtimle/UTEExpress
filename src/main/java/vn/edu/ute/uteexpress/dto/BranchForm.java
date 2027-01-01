package vn.edu.ute.uteexpress.dto;

import vn.edu.ute.uteexpress.entity.Branch;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class BranchForm {

    private Long id;

    @NotBlank(message = "Nhập mã bưu cục")
    @Size(max = 20, message = "Tối đa 20 ký tự")
    private String code;

    @NotBlank(message = "Nhập tên bưu cục")
    @Size(max = 150, message = "Tối đa 150 ký tự")
    private String name;

    @NotBlank(message = "Nhập địa chỉ")
    @Size(max = 255, message = "Tối đa 255 ký tự")
    private String address;

    @Size(max = 20, message = "Tối đa 20 ký tự")
    private String phone;

    @NotNull(message = "Chọn tỉnh, thành phố")
    private Long provinceId;

    private boolean hub;

    private boolean active = true;

    public static BranchForm of(Branch branch) {
        BranchForm form = new BranchForm();
        form.id = branch.getId();
        form.code = branch.getCode();
        form.name = branch.getName();
        form.address = branch.getAddress();
        form.phone = branch.getPhone();
        form.provinceId = branch.getProvince().getId();
        form.hub = branch.isHub();
        form.active = branch.isActive();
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

    public void setAddress(String address) {
        this.address = address;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Long getProvinceId() {
        return provinceId;
    }

    public void setProvinceId(Long provinceId) {
        this.provinceId = provinceId;
    }

    public void setHub(boolean hub) {
        this.hub = hub;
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

    public String getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }

    public boolean isHub() {
        return hub;
    }

    public boolean isActive() {
        return active;
    }
}

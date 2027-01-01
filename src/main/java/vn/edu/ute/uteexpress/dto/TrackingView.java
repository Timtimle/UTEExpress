package vn.edu.ute.uteexpress.dto;

import vn.edu.ute.uteexpress.entity.Shipment;
import vn.edu.ute.uteexpress.util.ViewUtils;

import java.util.List;

/** Dữ liệu tra cứu công khai: đã che tên và không có số điện thoại, địa chỉ chi tiết. */
public class TrackingView {

    private final String trackingCode;
    private final String status;
    private final String statusLabel;
    private final String tone;
    private final int step;
    private final String fromProvince;
    private final String toProvince;
    private final String senderName;
    private final String receiverName;
    private final String servicePackage;
    private final String expectedDate;
    private final List<EventView> events;

    public TrackingView(Shipment s, List<EventView> events) {
        this.trackingCode = s.getTrackingCode();
        this.status = s.getStatus().name();
        this.statusLabel = s.getStatus().getLabel();
        this.tone = s.getStatus().getTone();
        this.step = s.getStatus().getStep();
        this.fromProvince = s.getSenderProvince().getName();
        this.toProvince = s.getReceiverProvince().getName();
        this.senderName = ViewUtils.maskName(s.getSenderName());
        this.receiverName = ViewUtils.maskName(s.getReceiverName());
        this.servicePackage = s.getServicePackage().getName();
        this.expectedDate = ViewUtils.date(s.getExpectedDeliveryDate());
        this.events = events;
    }

    public String getTrackingCode() {
        return trackingCode;
    }

    public String getStatus() {
        return status;
    }

    public String getStatusLabel() {
        return statusLabel;
    }

    public String getTone() {
        return tone;
    }

    public int getStep() {
        return step;
    }

    public String getFromProvince() {
        return fromProvince;
    }

    public String getToProvince() {
        return toProvince;
    }

    public String getSenderName() {
        return senderName;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public String getServicePackage() {
        return servicePackage;
    }

    public String getExpectedDate() {
        return expectedDate;
    }

    public List<EventView> getEvents() {
        return events;
    }
}

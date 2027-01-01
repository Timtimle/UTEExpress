package vn.edu.ute.uteexpress.dto;

import vn.edu.ute.uteexpress.entity.TrackingEvent;
import vn.edu.ute.uteexpress.util.ViewUtils;

/** Một dòng hành trình, dùng cho JSP, REST và WebSocket. */
public class EventView {

    private final String status;
    private final String statusLabel;
    private final String tone;
    private final int step;
    private final String description;
    private final String location;
    private final String time;

    public EventView(TrackingEvent event) {
        this.status = event.getStatus().name();
        this.statusLabel = event.getStatus().getLabel();
        this.tone = event.getStatus().getTone();
        this.step = event.getStatus().getStep();
        this.description = event.getDescription();
        this.location = event.getLocation();
        this.time = ViewUtils.dt(event.getCreatedAt());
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

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public String getTime() {
        return time;
    }
}

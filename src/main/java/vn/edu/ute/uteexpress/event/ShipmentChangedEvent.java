package vn.edu.ute.uteexpress.event;

import vn.edu.ute.uteexpress.dto.EventView;

import java.util.Set;

/** Phát sau mỗi lần ghi hành trình; branchIds là các bưu cục cần làm mới bảng điều phối. */
public record ShipmentChangedEvent(String trackingCode, EventView event, Set<Long> branchIds) {
}

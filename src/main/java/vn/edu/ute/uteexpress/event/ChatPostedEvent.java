package vn.edu.ute.uteexpress.event;

import vn.edu.ute.uteexpress.dto.ChatView;

public record ChatPostedEvent(Long shipmentId, ChatView message) {
}

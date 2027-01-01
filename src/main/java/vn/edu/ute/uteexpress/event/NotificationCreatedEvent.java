package vn.edu.ute.uteexpress.event;

public record NotificationCreatedEvent(String username, Long id, String title, String content) {
}

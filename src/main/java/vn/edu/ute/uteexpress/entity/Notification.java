package vn.edu.ute.uteexpress.entity;

import jakarta.persistence.*;

/** Thông báo của người dùng, được đẩy ngay qua WebSocket khi tạo. */
@Entity
@Table(name = "notifications", indexes = @Index(name = "idx_notification_user", columnList = "user_id, seen"))
public class Notification extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 500)
    private String content;

    /** Đường dẫn nội bộ mở khi bấm vào thông báo. */
    @Column(length = 255)
    private String link;

    @Column(nullable = false)
    private boolean seen;

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public boolean isSeen() {
        return seen;
    }

    public void setSeen(boolean seen) {
        this.seen = seen;
    }
}

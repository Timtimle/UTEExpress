package vn.edu.ute.uteexpress.dto;

import vn.edu.ute.uteexpress.entity.ChatMessage;
import vn.edu.ute.uteexpress.util.ViewUtils;

/** Tin nhắn gửi tới trình duyệt. */
public class ChatView {

    private final Long id;
    private final Long authorId;
    private final String authorName;
    private final String authorRole;
    private final String content;
    private final String time;

    public ChatView(ChatMessage message) {
        this.id = message.getId();
        this.authorId = message.getAuthor().getId();
        this.authorName = message.getAuthor().getFullName();
        this.authorRole = message.getAuthor().getRole().getLabel();
        this.content = message.getContent();
        this.time = ViewUtils.dt(message.getCreatedAt());
    }

    public Long getId() {
        return id;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public String getAuthorRole() {
        return authorRole;
    }

    public String getContent() {
        return content;
    }

    public String getTime() {
        return time;
    }
}

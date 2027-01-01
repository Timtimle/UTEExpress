package vn.edu.ute.uteexpress.service;

import vn.edu.ute.uteexpress.entity.Notification;
import vn.edu.ute.uteexpress.entity.User;
import vn.edu.ute.uteexpress.enums.Role;
import vn.edu.ute.uteexpress.event.NotificationCreatedEvent;
import vn.edu.ute.uteexpress.exception.NotFoundException;
import vn.edu.ute.uteexpress.repository.NotificationRepository;
import vn.edu.ute.uteexpress.repository.UserRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher events;

    public NotificationService(NotificationRepository notificationRepository, UserRepository userRepository,
                               ApplicationEventPublisher events) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.events = events;
    }

    /** Lưu thông báo và phát sự kiện để RealtimeListener đẩy tới trình duyệt sau khi commit. */
    @Transactional
    public void send(User user, String title, String content, String link) {
        Notification n = new Notification();
        n.setUser(user);
        n.setTitle(title);
        n.setContent(content);
        n.setLink(link);
        notificationRepository.save(n);
        events.publishEvent(new NotificationCreatedEvent(user.getUsername(), n.getId(), title, content));
    }

    @Transactional
    public void notifyManagers(Long branchId, String title, String content, String link) {
        userRepository.findByRoleAndBranchIdAndEnabledTrueAndLockedFalseOrderByFullNameAsc(Role.MANAGER, branchId)
                .forEach(manager -> send(manager, title, content, link));
    }

    @Transactional(readOnly = true)
    public Page<Notification> list(Long userId, int page, int size) {
        return notificationRepository.findByUserIdOrderByIdDesc(userId, PageRequest.of(Math.max(page, 0), size));
    }

    @Transactional(readOnly = true)
    public long countUnseen(Long userId) {
        return notificationRepository.countByUserIdAndSeenFalse(userId);
    }

    /** Đánh dấu đã xem và trả về đường dẫn cần mở. */
    @Transactional
    public String open(Long id, Long userId) {
        Notification n = notificationRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy thông báo"));
        n.setSeen(true);
        return n.getLink() == null ? "/notifications" : n.getLink();
    }

    @Transactional
    public void markAllSeen(Long userId) {
        notificationRepository.markAllSeen(userId);
    }
}

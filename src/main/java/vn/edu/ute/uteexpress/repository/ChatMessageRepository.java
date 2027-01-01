package vn.edu.ute.uteexpress.repository;

import vn.edu.ute.uteexpress.entity.ChatMessage;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    @EntityGraph(attributePaths = "author")
    List<ChatMessage> findByShipmentIdOrderByIdAsc(Long shipmentId);
}

package vn.edu.ute.uteexpress.repository;

import vn.edu.ute.uteexpress.entity.TrackingEvent;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;

public interface TrackingEventRepository extends JpaRepository<TrackingEvent, Long> {

    @EntityGraph(attributePaths = "actor")
    List<TrackingEvent> findByShipmentIdOrderByCreatedAtDescIdDesc(Long shipmentId);
}

package vn.edu.ute.uteexpress.repository;

import vn.edu.ute.uteexpress.entity.Shipment;
import vn.edu.ute.uteexpress.enums.CodStatus;
import vn.edu.ute.uteexpress.enums.ShipmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ShipmentRepository extends JpaRepository<Shipment, Long>, JpaSpecificationExecutor<Shipment> {

    /** Nạp sẵn các quan hệ hiển thị trong danh sách để tránh truy vấn N+1. */
    @Override
    @EntityGraph(attributePaths = {"senderProvince", "receiverProvince", "originBranch", "destinationBranch", "servicePackage"})
    Page<Shipment> findAll(Specification<Shipment> spec, Pageable pageable);

    Optional<Shipment> findByTrackingCode(String trackingCode);

    boolean existsByTrackingCode(String trackingCode);

    /** Kiện đang nằm tại bưu cục và cần chuyển đi nơi khác (gồm cả hàng hoàn). */
    @EntityGraph(attributePaths = {"originBranch", "destinationBranch", "receiverProvince"})
    @Query("select s from Shipment s where s.currentBranch.id = :branchId and ("
            + "(s.status = vn.edu.ute.uteexpress.enums.ShipmentStatus.IN_WAREHOUSE and s.destinationBranch.id <> :branchId) or "
            + "(s.status = vn.edu.ute.uteexpress.enums.ShipmentStatus.RETURNING and s.originBranch.id <> :branchId)) order by s.id asc")
    List<Shipment> findReadyToTransfer(@Param("branchId") Long branchId);

    List<Shipment> findByPickupShipperIdAndStatusOrderByIdAsc(Long shipperId, ShipmentStatus status);

    List<Shipment> findByDeliveryShipperIdAndStatusInOrderByIdAsc(Long shipperId, Collection<ShipmentStatus> statuses);

    @Query("select count(s) from Shipment s where s.deliveryShipper.id = :shipperId and s.deliveredAt >= :since")
    long countDeliveredSince(@Param("shipperId") Long shipperId, @Param("since") LocalDateTime since);

    // ----- Thống kê: mỗi dòng là [khóa, số lượng, ...] -----

    @Query("select s.status, count(s) from Shipment s group by s.status")
    List<Object[]> countByStatus();

    @Query("select s.status, count(s) from Shipment s where s.sender.id = :senderId group by s.status")
    List<Object[]> countByStatusForSender(@Param("senderId") Long senderId);

    @Query("select s.status, count(s) from Shipment s where s.originBranch.id = :branchId "
            + "or s.destinationBranch.id = :branchId or s.currentBranch.id = :branchId group by s.status")
    List<Object[]> countByStatusForBranch(@Param("branchId") Long branchId);

    /** [năm, tháng, ngày, số đơn, tổng cước] theo ngày tạo, không tính đơn hủy. */
    @Query("select year(s.createdAt), month(s.createdAt), day(s.createdAt), count(s), sum(s.totalFee) from Shipment s "
            + "where s.createdAt >= :since and s.status <> vn.edu.ute.uteexpress.enums.ShipmentStatus.CANCELLED "
            + "group by year(s.createdAt), month(s.createdAt), day(s.createdAt)")
    List<Object[]> dailyTotals(@Param("since") LocalDateTime since);

    @Query("select year(s.createdAt), month(s.createdAt), day(s.createdAt), count(s), sum(s.totalFee) from Shipment s "
            + "where s.createdAt >= :since and s.status <> vn.edu.ute.uteexpress.enums.ShipmentStatus.CANCELLED "
            + "and s.originBranch.id = :branchId "
            + "group by year(s.createdAt), month(s.createdAt), day(s.createdAt)")
    List<Object[]> dailyTotalsForBranch(@Param("since") LocalDateTime since, @Param("branchId") Long branchId);

    /** [tên bưu cục gửi, số đơn, tổng cước], bưu cục doanh thu cao trước. */
    @Query("select s.originBranch.name, count(s), sum(s.totalFee) from Shipment s "
            + "where s.createdAt >= :since and s.status <> vn.edu.ute.uteexpress.enums.ShipmentStatus.CANCELLED "
            + "group by s.originBranch.name order by sum(s.totalFee) desc")
    List<Object[]> topBranches(@Param("since") LocalDateTime since, Pageable pageable);

    @Query("select coalesce(sum(s.codAmount), 0) from Shipment s where s.sender.id = :senderId and s.codStatus in :statuses")
    long sumCodForSender(@Param("senderId") Long senderId, @Param("statuses") Collection<CodStatus> statuses);

    @EntityGraph(attributePaths = "sender")
    List<Shipment> findByOriginBranchIdAndCodStatusOrderBySenderIdAscIdAsc(Long branchId, CodStatus codStatus);

    List<Shipment> findByOriginBranchIdAndSenderIdAndCodStatus(Long branchId, Long senderId, CodStatus codStatus);
}

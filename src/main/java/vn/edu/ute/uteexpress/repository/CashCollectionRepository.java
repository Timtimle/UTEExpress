package vn.edu.ute.uteexpress.repository;

import vn.edu.ute.uteexpress.entity.CashCollection;
import vn.edu.ute.uteexpress.enums.CashStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CashCollectionRepository extends JpaRepository<CashCollection, Long> {

    @EntityGraph(attributePaths = "shipment")
    List<CashCollection> findByShipperIdAndStatusOrderByIdAsc(Long shipperId, CashStatus status);

    @EntityGraph(attributePaths = "shipment")
    Page<CashCollection> findByShipperIdAndStatusOrderBySubmittedAtDesc(Long shipperId, CashStatus status, Pageable pageable);

    List<CashCollection> findByShipperIdAndBranchIdAndStatus(Long shipperId, Long branchId, CashStatus status);

    /** Tiền đang giữ của từng shipper trong bưu cục: [id shipper, số khoản, tổng tiền]. */
    @Query("select c.shipper.id, count(c), sum(c.amount) from CashCollection c "
            + "where c.branch.id = :branchId and c.status = vn.edu.ute.uteexpress.enums.CashStatus.HELD group by c.shipper.id")
    List<Object[]> sumHeldByShipper(@Param("branchId") Long branchId);

    @Query("select coalesce(sum(c.amount), 0) from CashCollection c "
            + "where c.shipper.id = :shipperId and c.status = vn.edu.ute.uteexpress.enums.CashStatus.HELD")
    long sumHeld(@Param("shipperId") Long shipperId);
}

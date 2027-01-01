package vn.edu.ute.uteexpress.repository;

import vn.edu.ute.uteexpress.entity.Trip;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TripRepository extends JpaRepository<Trip, Long> {

    boolean existsByCode(String code);

    @EntityGraph(attributePaths = {"fromBranch", "toBranch"})
    @Query("select t from Trip t where t.fromBranch.id = :branchId or t.toBranch.id = :branchId order by t.id desc")
    Page<Trip> findByBranch(@Param("branchId") Long branchId, Pageable pageable);

    @Query("select count(t) from Trip t where t.toBranch.id = :branchId and t.status = vn.edu.ute.uteexpress.enums.TripStatus.IN_TRANSIT")
    long countIncoming(@Param("branchId") Long branchId);

    /** Số kiện hàng của từng chuyến: [id chuyến, số kiện]. */
    @Query("select t.id, count(s) from Trip t join t.shipments s where t.id in :ids group by t.id")
    List<Object[]> countShipments(@Param("ids") List<Long> ids);
}

package vn.edu.ute.uteexpress.repository;

import vn.edu.ute.uteexpress.entity.Voucher;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VoucherRepository extends JpaRepository<Voucher, Long> {

    Optional<Voucher> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);

    List<Voucher> findAllByOrderByEndDateDesc();

    /** Trừ lượt dùng trong một câu lệnh nên không bị dùng quá số lượng khi nhiều người đặt cùng lúc. */
    @Modifying
    @Query("update Voucher v set v.usedCount = v.usedCount + 1 where v.id = :id and v.usedCount < v.quantity")
    int consume(@Param("id") Long id);

    @Modifying
    @Query("update Voucher v set v.usedCount = v.usedCount - 1 where v.id = :id and v.usedCount > 0")
    int release(@Param("id") Long id);
}

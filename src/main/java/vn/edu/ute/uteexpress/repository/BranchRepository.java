package vn.edu.ute.uteexpress.repository;

import vn.edu.ute.uteexpress.entity.Branch;
import vn.edu.ute.uteexpress.enums.Region;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface BranchRepository extends JpaRepository<Branch, Long>, JpaSpecificationExecutor<Branch> {

    @EntityGraph(attributePaths = "province")
    List<Branch> findByActiveTrueOrderByNameAsc();

    Optional<Branch> findFirstByProvinceIdAndActiveTrueOrderByIdAsc(Long provinceId);

    /** Tỉnh chưa có bưu cục thì dùng kho trung chuyển của miền. */
    Optional<Branch> findFirstByProvinceRegionAndHubTrueAndActiveTrueOrderByIdAsc(Region region);

    boolean existsByCodeIgnoreCase(String code);
}

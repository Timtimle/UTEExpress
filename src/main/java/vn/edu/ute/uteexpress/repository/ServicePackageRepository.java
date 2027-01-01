package vn.edu.ute.uteexpress.repository;

import vn.edu.ute.uteexpress.entity.ServicePackage;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServicePackageRepository extends JpaRepository<ServicePackage, Long> {

    List<ServicePackage> findByActiveTrueOrderBySortOrderAsc();

    List<ServicePackage> findAllByOrderBySortOrderAsc();

    boolean existsByCodeIgnoreCase(String code);
}

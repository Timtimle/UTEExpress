package vn.edu.ute.uteexpress.repository;

import vn.edu.ute.uteexpress.entity.User;
import vn.edu.ute.uteexpress.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

    @EntityGraph(attributePaths = "branch")
    Optional<User> findByUsername(String username);

    @EntityGraph(attributePaths = "branch")
    Optional<User> findByUsernameOrEmail(String username, String email);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    List<User> findByRoleAndBranchIdOrderByFullNameAsc(Role role, Long branchId);

    List<User> findByRoleAndBranchIdAndEnabledTrueAndLockedFalseOrderByFullNameAsc(Role role, Long branchId);

    List<User> findByRoleAndLockedFalse(Role role);

    long countByRole(Role role);
}

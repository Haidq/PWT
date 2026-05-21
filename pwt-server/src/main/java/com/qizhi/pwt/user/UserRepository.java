package com.qizhi.pwt.user;

import com.qizhi.pwt.common.Role;
import com.qizhi.pwt.user.model.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    List<User> findAllByOrderByCreatedAtDesc();

    long countByRoleAndActive(Role role, boolean active);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u WHERE u.role = :role AND u.active = :active")
    List<User> findActiveByRoleWithLock(@Param("role") Role role, @Param("active") boolean active);

    List<User> findByRoleAndActive(Role role, boolean active);

    List<User> findByRole(Role role);

    List<User> findByActiveTrue();

    long countByActive(boolean active);
}

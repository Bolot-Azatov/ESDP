package org.test.esdp.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findById(Long id);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findAllByOrderByCreatedAtDesc();

    List<User> findByRoleOrderByCreatedAtDesc(User.Role role);

    List<User> findByEmailContainingIgnoreCaseOrderByCreatedAtDesc(String email);

    Page<User> findByRole(User.Role role, Pageable pageable);

    Page<User> findByEmailContainingIgnoreCase(String email, Pageable pageable);

    Page<User> findByEmailContainingIgnoreCaseAndRole(String email, User.Role role, Pageable pageable);

    long countByRole(User.Role role);

    long countByCreatedAtAfter(java.time.LocalDateTime date);

    long countByRoleAndCreatedAtAfter(User.Role role, java.time.LocalDateTime date);

}
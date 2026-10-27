package org.test.esdp.repository;

import org.test.esdp.model.User;

import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findById(Long id);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findAllByOrderByCreatedAtDesc();

    List<User> findByRoleOrderByCreatedAtDesc(User.Role role);

    List<User> findByEmailContainingIgnoreCaseOrderByCreatedAtDesc(String email);

}
package org.test.esdp.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.id = :id")
    Optional<User> findByIdForUpdate(@Param("id") Long id);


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

    Optional<User> findByTelegramLinkCode(String telegramLinkCode);

    Optional<User> findByTelegramChatId(Long telegramChatId);

    List<User> findByRoleAndTelegramChatIdIsNotNull(User.Role role);

    @Transactional
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update User u set u.telegramChatId = null where u.telegramChatId = :chatId")
    int clearTelegramChatId(@Param("chatId") Long chatId);

}
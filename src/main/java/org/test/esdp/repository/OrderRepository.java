package org.test.esdp.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.test.esdp.model.Order;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Order> findFirstByUserIdAndCourseIdAndStatus(Long userId,
                                                          Long courseId,
                                                          Order.OrderStatus status);

    List<Order> findAllByOrderByCreatedAtDesc();

    Page<Order> findByStatus(Order.OrderStatus status, Pageable pageable);

    Page<Order> findByUserId(Long userId, Pageable pageable);

    List<Order> findByStatusAndUpdatedAtAfter(Order.OrderStatus status, LocalDateTime from);

    long countByStatus(Order.OrderStatus status);

    @Query("select o.currency, sum(o.amount) from Order o where o.status = :status group by o.currency")
    List<Object[]> sumAmountByCurrency(@Param("status") Order.OrderStatus status);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Order o set o.status = :newStatus, o.updatedAt = local datetime where o.id = :id and o.status = :oldStatus")
    int changeStatus(@Param("id") Long id,
                     @Param("oldStatus") Order.OrderStatus oldStatus,
                     @Param("newStatus") Order.OrderStatus newStatus);

    long countByStatusAndUpdatedAtAfter(Order.OrderStatus status, LocalDateTime date);

    long countByStatusAndUpdatedAtGreaterThanEqualAndUpdatedAtLessThan(
            Order.OrderStatus status,
            LocalDateTime from,
            LocalDateTime to
    );

    List<Order> findByStatusAndPaidAtGreaterThanEqualAndPaidAtLessThan(
            Order.OrderStatus status,
            LocalDateTime from,
            LocalDateTime to
    );

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Order o set o.status = :newStatus, o.updatedAt = :updatedAt where o.id = :id and o.status = :oldStatus")
    int changeStatus(@Param("id") Long id,
                     @Param("oldStatus") Order.OrderStatus oldStatus,
                     @Param("newStatus") Order.OrderStatus newStatus,
                     @Param("updatedAt") LocalDateTime updatedAt);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Order o set o.status = :newStatus, o.paidAt = :paidAt, o.updatedAt = :paidAt, o.paymentId = :paymentId where o.id = :id and o.status = :oldStatus")
    int markPaidWithPayment(@Param("id") Long id,
                            @Param("oldStatus") Order.OrderStatus oldStatus,
                            @Param("newStatus") Order.OrderStatus newStatus,
                            @Param("paidAt") LocalDateTime paidAt,
                            @Param("paymentId") String paymentId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Order o set o.status = :newStatus, o.paidAt = :paidAt, o.updatedAt = :paidAt where o.id = :id and o.status = :oldStatus")
    int markPaid(@Param("id") Long id,
                 @Param("oldStatus") Order.OrderStatus oldStatus,
                 @Param("newStatus") Order.OrderStatus newStatus,
                 @Param("paidAt") LocalDateTime paidAt);

    long countByStatusAndPaidAtAfter(Order.OrderStatus status, LocalDateTime date);

    long countByStatusAndPaidAtGreaterThanEqualAndPaidAtLessThan(
            Order.OrderStatus status,
            LocalDateTime from,
            LocalDateTime to
    );

    Optional<Order> findFirstByUserIdAndProductIdAndStatus(Long userId,
                                                           Long productId,
                                                           Order.OrderStatus status);

    boolean existsByUserIdAndProductIdAndStatus(Long userId,
                                                Long productId,
                                                Order.OrderStatus status);

    @Query("select o from Order o join fetch o.product where o.user.id = :userId and o.status = :status order by o.paidAt desc, o.id desc")
    List<Order> findPaidProductOrders(@Param("userId") Long userId, @Param("status") Order.OrderStatus status);
}
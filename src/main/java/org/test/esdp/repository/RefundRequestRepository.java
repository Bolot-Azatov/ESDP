package org.test.esdp.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.RefundRequest;

import java.util.Collection;
import java.util.List;

public interface RefundRequestRepository extends JpaRepository<RefundRequest, Long> {

    boolean existsByOrderIdAndStatusIn(Long orderId, Collection<RefundRequest.Status> statuses);

    List<RefundRequest> findByOrderIdOrderByCreatedAtDesc(Long orderId);

    List<RefundRequest> findByUserIdOrderByCreatedAtDesc(Long userId);

    @EntityGraph(attributePaths = {"order", "order.course", "order.product", "user"})
    Page<RefundRequest> findByStatus(RefundRequest.Status status, Pageable pageable);

    @EntityGraph(attributePaths = {"order", "order.course", "order.product", "user"})
    Page<RefundRequest> findAllBy(Pageable pageable);
}

package org.test.esdp.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.CorporateRequest;

public interface CorporateRequestRepository extends JpaRepository<CorporateRequest, Long> {

    Page<CorporateRequest> findByStatus(CorporateRequest.Status status, Pageable pageable);

    Page<CorporateRequest> findAllByOrderByCreatedAtDescIdDesc(Pageable pageable);

    Page<CorporateRequest> findByStatusOrderByCreatedAtDescIdDesc(CorporateRequest.Status status, Pageable pageable);

    long countByStatus(CorporateRequest.Status status);
}
package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.test.esdp.model.Certificate;

import java.util.List;
import java.util.Optional;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {

    Optional<Certificate> findByEnrollmentId(Long enrollmentId);

    Optional<Certificate> findByVerificationCode(String code);

    @Query("""
            select c from Certificate c
            join fetch c.enrollment e
            join fetch e.course
            where e.user.id = :userId
            order by c.issuedDate desc, c.id desc
            """)
    List<Certificate> findAllForUser(@Param("userId") Long userId);

    @Query("""
            select c from Certificate c
            join c.enrollment e
            where c.id = :certificateId and e.user.id = :userId
            """)
    Optional<Certificate> findOwnedById(
            @Param("certificateId") Long certificateId,
            @Param("userId") Long userId
    );


    @Query("""
        select c from Certificate c
        join fetch c.enrollment e
        join fetch e.user
        join fetch e.course
        where c.id = :id
        """)
    Optional<Certificate> findWithDetailsById(
            @Param("id") Long id
    );
}
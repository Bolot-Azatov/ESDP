package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.test.esdp.model.Company;

import java.util.List;
import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    @Query("SELECT c FROM Company c WHERE lower(c.name) = lower(:name)")
    Optional<Company> findByNameIgnoreCase(@Param("name") String name);

    @Modifying
    @Query(value = """
            INSERT INTO companies (name)
            VALUES (:name)
            ON CONFLICT ((lower(name))) DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(@Param("name") String name);

    List<Company> findAllByOrderByNameAsc();
}

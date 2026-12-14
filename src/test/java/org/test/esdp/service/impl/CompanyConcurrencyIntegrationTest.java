package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.test.esdp.model.Company;
import org.test.esdp.repository.CompanyRepository;
import org.test.esdp.service.CompanyService;

import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class CompanyConcurrencyIntegrationTest {

    @Autowired
    private CompanyService companyService;

    @Autowired
    private CompanyRepository companyRepository;

    @Test
    void concurrentFindOrCreateReturnsOneCompany() throws Exception {
        String name = "Concurrent-" + UUID.randomUUID();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        Callable<Company> create = () -> {
            ready.countDown();
            if (!start.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Start timeout");
            }
            return companyService.findOrCreate(name);
        };
        Callable<Company> createUpper = () -> {
            ready.countDown();
            if (!start.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Start timeout");
            }
            return companyService.findOrCreate(name.toUpperCase(Locale.ROOT));
        };

        Long companyId = null;
        try {
            Future<Company> first = executor.submit(create);
            Future<Company> second = executor.submit(createUpper);
            if (!ready.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Workers did not start");
            }
            start.countDown();

            Company a = first.get(20, TimeUnit.SECONDS);
            Company b = second.get(20, TimeUnit.SECONDS);
            companyId = a.getId();

            assertNotNull(companyId);
            assertEquals(companyId, b.getId());
            assertEquals(1L, companyRepository.findAll().stream()
                    .filter(company -> name.equalsIgnoreCase(company.getName()))
                    .count());
        } finally {
            start.countDown();
            executor.shutdownNow();
            if (companyId != null) {
                companyRepository.deleteById(companyId);
            }
        }
    }
}

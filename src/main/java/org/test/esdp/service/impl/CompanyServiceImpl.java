package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.model.Company;
import org.test.esdp.repository.CompanyRepository;
import org.test.esdp.service.CompanyService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Company> findAll() {
        return companyRepository.findAllByOrderByNameAsc();
    }

    @Override
    @Transactional
    public Company findOrCreate(String name) {
        String normalized = name.trim().replaceAll("\\s+", " ");
        Optional<Company> existing = companyRepository.findByNameIgnoreCase(normalized);
        if (existing.isPresent()) {
            return existing.get();
        }
        companyRepository.insertIfAbsent(normalized);

        return companyRepository.findByNameIgnoreCase(normalized)
                .orElseThrow(() -> new IllegalStateException(
                        "Не удалось найти компанию после создания"));
    }
}

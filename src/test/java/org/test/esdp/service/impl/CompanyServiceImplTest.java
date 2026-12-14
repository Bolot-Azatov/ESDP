package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.test.esdp.model.Company;
import org.test.esdp.repository.CompanyRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompanyServiceImplTest {

    @Mock
    private CompanyRepository companyRepository;

    @InjectMocks
    private CompanyServiceImpl companyService;

    @Test
    void existingCompanyIsFoundIgnoringCaseAndSpaces() {
        Company alpha = Company.builder().name("ООО Альфа").build();
        when(companyRepository.findByNameIgnoreCase("ооо альфа")).thenReturn(Optional.of(alpha));

        Company result = companyService.findOrCreate("  ооо   альфа ");

        assertSame(alpha, result);
        verify(companyRepository, never()).save(any());
    }

    @Test
    void newCompanyIsSavedWithNormalizedName() {
        when(companyRepository.findByNameIgnoreCase("ООО Бета")).thenReturn(Optional.empty());
        when(companyRepository.save(any(Company.class))).thenAnswer(call -> call.getArgument(0));

        companyService.findOrCreate(" ООО  Бета ");

        ArgumentCaptor<Company> captor = ArgumentCaptor.forClass(Company.class);
        verify(companyRepository).save(captor.capture());
        assertEquals("ООО Бета", captor.getValue().getName());
    }
}

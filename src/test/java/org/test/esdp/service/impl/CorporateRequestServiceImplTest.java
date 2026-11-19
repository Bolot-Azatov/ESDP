package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.test.esdp.dto.CorporateRequestForm;
import org.test.esdp.model.CorporateRequest;
import org.test.esdp.model.Course;
import org.test.esdp.repository.CorporateRequestRepository;
import org.test.esdp.repository.CourseRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CorporateRequestServiceImplTest {

    @Mock
    private CorporateRequestRepository corporateRequestRepository;
    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CorporateRequestServiceImpl corporateRequestService;

    @Test
    void filledHoneypotRequestIsNotSaved() {
        CorporateRequestForm form = form();
        form.setHoneypot("http://spam.example");

        corporateRequestService.createRequest(form);

        verify(corporateRequestRepository, never()).save(any());
        verifyNoInteractions(courseRepository);
    }

    @Test
    void requestIsSavedWithCleanedFields() {
        Course course = new Course();
        course.setId(3L);
        when(courseRepository.findById(3L)).thenReturn(Optional.of(course));
        CorporateRequestForm form = form();
        form.setCourseId(3L);

        corporateRequestService.createRequest(form);

        CorporateRequest saved = savedRequest();
        assertEquals("ОсОО Тест", saved.getCompanyName());
        assertEquals("Азамат", saved.getContactName());
        assertEquals("hr@company.kg", saved.getEmail());
        assertNull(saved.getPhone());
        assertNull(saved.getMessage());
        assertEquals(25, saved.getEmployeesCount());
        assertSame(course, saved.getCourse());
        assertEquals(CorporateRequest.Status.NEW, saved.getStatus());
    }

    @Test
    void requestWithUnknownCourseIsSavedWithoutCourse() {
        when(courseRepository.findById(99L)).thenReturn(Optional.empty());
        CorporateRequestForm form = form();
        form.setCourseId(99L);
        form.setPhone(" +996 555 000 000 ");
        form.setMessage(" Нужно обучение для 25 сотрудников ");

        corporateRequestService.createRequest(form);

        CorporateRequest saved = savedRequest();
        assertNull(saved.getCourse());
        assertEquals("+996 555 000 000", saved.getPhone());
        assertEquals("Нужно обучение для 25 сотрудников", saved.getMessage());
    }

    @ParameterizedTest
    @CsvSource({"NEW, IN_PROGRESS", "IN_PROGRESS, DONE"})
    void statusMovesOneStepForward(CorporateRequest.Status from, CorporateRequest.Status to) {
        CorporateRequest request = request(from);
        when(corporateRequestRepository.findById(5L)).thenReturn(Optional.of(request));

        corporateRequestService.updateStatus(5L, to);

        assertEquals(to, request.getStatus());
        verify(corporateRequestRepository).save(request);
    }

    @ParameterizedTest
    @CsvSource({
            "NEW, NEW",
            "NEW, DONE",
            "IN_PROGRESS, NEW",
            "IN_PROGRESS, IN_PROGRESS",
            "DONE, NEW",
            "DONE, IN_PROGRESS",
            "DONE, DONE"
    })
    void otherStatusChangesAreRejected(CorporateRequest.Status from, CorporateRequest.Status to) {
        CorporateRequest request = request(from);
        when(corporateRequestRepository.findById(5L)).thenReturn(Optional.of(request));

        assertThrows(IllegalArgumentException.class, () -> corporateRequestService.updateStatus(5L, to));

        assertEquals(from, request.getStatus());
        verify(corporateRequestRepository, never()).save(any());
    }

    @Test
    void unknownRequestIsRejected() {
        when(corporateRequestRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> corporateRequestService.updateStatus(404L, CorporateRequest.Status.IN_PROGRESS));
    }

    private CorporateRequest savedRequest() {
        ArgumentCaptor<CorporateRequest> saved = ArgumentCaptor.forClass(CorporateRequest.class);
        verify(corporateRequestRepository).save(saved.capture());
        return saved.getValue();
    }

    private CorporateRequest request(CorporateRequest.Status status) {
        return CorporateRequest.builder()
                .companyName("ОсОО Тест")
                .contactName("Азамат")
                .email("hr@company.kg")
                .status(status)
                .build();
    }

    private CorporateRequestForm form() {
        CorporateRequestForm form = new CorporateRequestForm();
        form.setCompanyName("  ОсОО Тест ");
        form.setContactName(" Азамат ");
        form.setEmail(" HR@Company.KG ");
        form.setPhone("   ");
        form.setMessage("");
        form.setEmployeesCount(25);
        return form;
    }
}

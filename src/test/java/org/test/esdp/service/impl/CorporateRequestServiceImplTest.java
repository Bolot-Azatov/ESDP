package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.test.esdp.dto.CorporateRequestForm;
import org.test.esdp.model.CorporateRequest;
import org.test.esdp.model.Course;
import org.test.esdp.repository.CorporateRequestRepository;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.service.NotificationService;

import java.util.List;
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

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private CorporateRequestServiceImpl corporateRequestService;

    @Test
    void createRequestWithHoneypotFilledIsDroppedSilently() {
        CorporateRequestForm form = form();
        form.setHoneypot("http://spam-bot.site");

        corporateRequestService.createRequest(form);

        verify(corporateRequestRepository, never()).save(any());
        verifyNoInteractions(notificationService);
    }

    @Test
    void createRequestSuccessWithCourseAssociation() {
        CorporateRequestForm form = new CorporateRequestForm();
        form.setCompanyName(" ОсОО Ромашка ");
        form.setContactName(" Иван Петров ");
        form.setEmail(" HR@ROMASHKA.KG ");
        form.setPhone(" +996 555 123 456 ");
        form.setEmployeesCount(25);
        form.setCourseId(5L);
        form.setMessage(" Нужен безналичный расчет ");

        Course course = new Course();
        course.setId(5L);
        when(courseRepository.findById(5L)).thenReturn(Optional.of(course));

        when(corporateRequestRepository.save(any(CorporateRequest.class)))
                .thenAnswer(invocation -> {
                    CorporateRequest saved = invocation.getArgument(0);
                    saved.setId(100L);
                    return saved;
                });

        corporateRequestService.createRequest(form);

        ArgumentCaptor<CorporateRequest> captor = ArgumentCaptor.forClass(CorporateRequest.class);
        verify(corporateRequestRepository).save(captor.capture());

        CorporateRequest saved = captor.getValue();
        assertEquals("ОсОО Ромашка", saved.getCompanyName());
        assertEquals("Иван Петров", saved.getContactName());
        assertEquals("hr@romashka.kg", saved.getEmail());
        assertEquals("+996 555 123 456", saved.getPhone());
        assertEquals(25, saved.getEmployeesCount());
        assertEquals(course, saved.getCourse());
        assertEquals("Нужен безналичный расчет", saved.getMessage());
        assertEquals(CorporateRequest.Status.NEW, saved.getStatus());

        verify(courseRepository).findById(5L);
        verify(notificationService).notifyAdmins("telegram.notify.corporate.new", "/admin/corporate-requests");
    }

    @Test
    void requestIsSavedWithCleanedFields() {
        Course course = new Course();
        course.setId(3L);
        when(courseRepository.findById(3L)).thenReturn(Optional.of(course));
        CorporateRequestForm form = form();
        form.setCourseId(3L);

        when(corporateRequestRepository.save(any(CorporateRequest.class)))
                .thenAnswer(invocation -> {
                    CorporateRequest saved = invocation.getArgument(0);
                    saved.setId(100L);
                    return saved;
                });

        corporateRequestService.createRequest(form);

        ArgumentCaptor<CorporateRequest> captor = ArgumentCaptor.forClass(CorporateRequest.class);
        verify(corporateRequestRepository).save(captor.capture());
        CorporateRequest saved = captor.getValue();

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

        when(corporateRequestRepository.save(any(CorporateRequest.class)))
                .thenAnswer(invocation -> {
                    CorporateRequest saved = invocation.getArgument(0);
                    saved.setId(100L);
                    return saved;
                });

        corporateRequestService.createRequest(form);

        ArgumentCaptor<CorporateRequest> captor = ArgumentCaptor.forClass(CorporateRequest.class);
        verify(corporateRequestRepository).save(captor.capture());
        CorporateRequest saved = captor.getValue();

        assertNull(saved.getCourse());
        assertEquals("+996 555 000 000", saved.getPhone());
        assertEquals("Нужно обучение для 25 сотрудников", saved.getMessage());
    }

    @Test
    void getCoursesReturnsPublishedCoursesOrdered() {
        Course course = new Course();
        course.setTitle("Тестовый курс");
        when(courseRepository.findByIsPublishedTrueOrderBySortOrderAsc()).thenReturn(List.of(course));

        List<Course> courses = corporateRequestService.getCourses();

        assertEquals(1, courses.size());
        assertEquals("Тестовый курс", courses.get(0).getTitle());
    }

    @Test
    void getRequestsClampsPageIfOutOfBounds() {
        Page<CorporateRequest> emptyPage = new PageImpl<>(List.of(), PageRequest.of(5, 10), 10);
        Page<CorporateRequest> lastPage = new PageImpl<>(List.of(new CorporateRequest()), PageRequest.of(0, 10), 10);

        when(corporateRequestRepository.findAllByOrderByCreatedAtDescIdDesc(PageRequest.of(5, 10)))
                .thenReturn(emptyPage);
        when(corporateRequestRepository.findAllByOrderByCreatedAtDescIdDesc(PageRequest.of(0, 10)))
                .thenReturn(lastPage);

        Page<CorporateRequest> result = corporateRequestService.getRequests(null, 5, 10);

        assertEquals(1, result.getContent().size());
    }

    @Test
    void getRequestsHandlesNegativePage() {
        Page<CorporateRequest> firstPage = new PageImpl<>(List.of(new CorporateRequest()), PageRequest.of(0, 10), 1);
        when(corporateRequestRepository.findAllByOrderByCreatedAtDescIdDesc(PageRequest.of(0, 10)))
                .thenReturn(firstPage);

        Page<CorporateRequest> result = corporateRequestService.getRequests(null, -1, 10);

        assertEquals(0, result.getNumber());
        assertEquals(1, result.getContent().size());
    }

    @ParameterizedTest
    @CsvSource({
            "NEW, IN_PROGRESS",
            "IN_PROGRESS, DONE"
    })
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
package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.dto.CorporateRequestForm;
import org.test.esdp.model.CorporateRequest;
import org.test.esdp.model.Course;
import org.test.esdp.repository.CorporateRequestRepository;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.service.PracticeService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CorporateRequestServiceImplTest {

    @Mock
    private CorporateRequestRepository corporateRequestRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CorporateRequestServiceImpl corporateRequestService;

    @MockitoBean
    private PracticeService practiceService;

    @Test
    void createRequestWithHoneypotFilledIsDroppedSilently() {
        CorporateRequestForm form = new CorporateRequestForm();
        form.setCompanyName("Spam Corp");
        form.setHoneypot("http://spam-bot.site");

        corporateRequestService.createRequest(form);

        verify(corporateRequestRepository, never()).save(any());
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
    }

    @Test
    void updateStatusAllowedTransitions() {
        CorporateRequest req1 = CorporateRequest.builder().status(CorporateRequest.Status.NEW).build();
        when(corporateRequestRepository.findById(1L)).thenReturn(Optional.of(req1));

        corporateRequestService.updateStatus(1L, CorporateRequest.Status.IN_PROGRESS);
        assertEquals(CorporateRequest.Status.IN_PROGRESS, req1.getStatus());

        CorporateRequest req2 = CorporateRequest.builder().status(CorporateRequest.Status.IN_PROGRESS).build();
        when(corporateRequestRepository.findById(2L)).thenReturn(Optional.of(req2));

        corporateRequestService.updateStatus(2L, CorporateRequest.Status.DONE);
        assertEquals(CorporateRequest.Status.DONE, req2.getStatus());
    }

    @Test
    void updateStatusDisallowedTransitionsThrowException() {
        CorporateRequest reqNew = CorporateRequest.builder().status(CorporateRequest.Status.NEW).build();
        when(corporateRequestRepository.findById(1L)).thenReturn(Optional.of(reqNew));

        assertThrows(IllegalArgumentException.class,
                () -> corporateRequestService.updateStatus(1L, CorporateRequest.Status.DONE));

        CorporateRequest reqInProgress = CorporateRequest.builder().status(CorporateRequest.Status.IN_PROGRESS).build();
        when(corporateRequestRepository.findById(2L)).thenReturn(Optional.of(reqInProgress));

        assertThrows(IllegalArgumentException.class,
                () -> corporateRequestService.updateStatus(2L, CorporateRequest.Status.NEW));

        CorporateRequest reqDone = CorporateRequest.builder().status(CorporateRequest.Status.DONE).build();
        when(corporateRequestRepository.findById(3L)).thenReturn(Optional.of(reqDone));

        assertThrows(IllegalArgumentException.class,
                () -> corporateRequestService.updateStatus(3L, CorporateRequest.Status.IN_PROGRESS));
    }

    @Test
    void updateStatusThrowsExceptionWhenNotFound() {
        when(corporateRequestRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> corporateRequestService.updateStatus(99L, CorporateRequest.Status.IN_PROGRESS));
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
}
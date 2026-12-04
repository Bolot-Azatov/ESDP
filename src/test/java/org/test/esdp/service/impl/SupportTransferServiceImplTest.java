package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.SupportThread;
import org.test.esdp.model.ThreadMessage;
import org.test.esdp.model.User;
import org.test.esdp.repository.SupportThreadRepository;
import org.test.esdp.repository.ThreadMessageRepository;
import org.test.esdp.service.NotificationService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SupportTransferServiceImplTest {

    @Mock
    private SupportThreadRepository supportThreadRepository;

    @Mock
    private ThreadMessageRepository threadMessageRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private SupportTransferServiceImpl supportTransferService;

    @Test
    void openThreadGoesToNewCuratorWithNote() {
        User oldCurator = user(10L, "Старый", "Куратор");
        User newCurator = user(20L, "Новый", "Куратор");
        SupportThread thread = threadOf(oldCurator);
        when(supportThreadRepository.findNotClosedByStudentAndCourse(1L, 5L, SupportThread.ThreadStatus.CLOSED))
                .thenReturn(List.of(thread));

        int transferred = supportTransferService.transferOpenThreads(enrollment(), newCurator);

        assertEquals(1, transferred);
        assertSame(newCurator, thread.getCurator());
        verify(supportThreadRepository).save(thread);

        ArgumentCaptor<ThreadMessage> note = ArgumentCaptor.forClass(ThreadMessage.class);
        verify(threadMessageRepository).save(note.capture());
        assertSame(newCurator, note.getValue().getSender());
        assertTrue(note.getValue().getMessage().contains("Новый Куратор"));
        verify(notificationService).notifyUser(newCurator, "telegram.notify.question.transferred", "/curator/questions/100");
    }

    @Test
    void threadOfSameCuratorIsNotTouched() {
        User curator = user(10L, "Тот же", "Куратор");
        SupportThread thread = threadOf(curator);
        when(supportThreadRepository.findNotClosedByStudentAndCourse(1L, 5L, SupportThread.ThreadStatus.CLOSED))
                .thenReturn(List.of(thread));

        int transferred = supportTransferService.transferOpenThreads(enrollment(), user(10L, "Тот же", "Куратор"));

        assertEquals(0, transferred);
        verify(supportThreadRepository, never()).save(any());
        verify(threadMessageRepository, never()).save(any());
        verifyNoInteractions(notificationService);
    }

    @Test
    void removedCuratorLeavesThreadWithoutCuratorAndWithoutNote() {
        SupportThread thread = threadOf(user(10L, "Старый", "Куратор"));
        when(supportThreadRepository.findNotClosedByStudentAndCourse(1L, 5L, SupportThread.ThreadStatus.CLOSED))
                .thenReturn(List.of(thread));

        int transferred = supportTransferService.transferOpenThreads(enrollment(), null);

        assertEquals(1, transferred);
        assertNull(thread.getCurator());
        verify(threadMessageRepository, never()).save(any());
        verifyNoInteractions(notificationService);
    }

    private Enrollment enrollment() {
        Course course = new Course();
        course.setId(5L);
        Enrollment enrollment = new Enrollment();
        enrollment.setId(7L);
        enrollment.setUser(user(1L, "Тест", "Ученик"));
        enrollment.setCourse(course);
        return enrollment;
    }

    private SupportThread threadOf(User curator) {
        SupportThread thread = new SupportThread();
        thread.setId(100L);
        thread.setCurator(curator);
        thread.setStatus(SupportThread.ThreadStatus.WAITING_CURATOR);
        return thread;
    }

    private User user(Long id, String firstName, String lastName) {
        User user = new User();
        user.setId(id);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        return user;
    }
}

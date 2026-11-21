package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.SupportThread;
import org.test.esdp.model.User;
import org.test.esdp.repository.SupportThreadRepository;
import org.test.esdp.repository.ThreadMessageRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.EnrollmentService;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupportServiceImplTest {

    @Mock
    private SupportThreadRepository supportThreadRepository;

    @Mock
    private ThreadMessageRepository threadMessageRepository;

    @Mock
    private AccessService accessService;

    @Mock
    private CourseService courseService;

    @Mock
    private EnrollmentService enrollmentService;

    @InjectMocks
    private SupportServiceImpl supportService;

    @Test
    void createThread_success() {
        User student = user(1L, "student@test.local", User.Role.STUDENT);
        ModuleItem item = new ModuleItem();
        item.setId(10L);
        item.setTitle("Урок по сну");

        when(courseService.getVisibleItem(5L, 10L)).thenReturn(item);

        SupportThread thread = supportService.createThread(student, 5L, 10L, "Помогите разобраться");

        assertNotNull(thread);
        assertEquals(SupportThread.ThreadStatus.WAITING_CURATOR, thread.getStatus());
        verify(supportThreadRepository).save(any(SupportThread.class));
        verify(threadMessageRepository).save(any());
    }

    @Test
    void reply_throwsException_whenThreadClosed() {
        User student = user(1L, "student@test.local", User.Role.STUDENT);
        SupportThread closedThread = new SupportThread();
        closedThread.setId(100L);
        closedThread.setStudent(student);
        closedThread.setStatus(SupportThread.ThreadStatus.CLOSED);

        when(supportThreadRepository.findById(100L)).thenReturn(Optional.of(closedThread));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                supportService.reply(100L, student, "Еще вопрос")
        );

        assertTrue(ex.getMessage().contains("Вопрос закрыт"));
        verify(threadMessageRepository, never()).save(any());
    }

    @Test
    void getForUser_throwsForbidden_whenUserNotParticipant() {
        User owner = user(1L, "student1@test.local", User.Role.STUDENT);
        User stranger = user(2L, "student2@test.local", User.Role.STUDENT);

        SupportThread thread = new SupportThread();
        thread.setId(100L);
        thread.setStudent(owner);

        when(supportThreadRepository.findById(100L)).thenReturn(Optional.of(thread));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                supportService.getForUser(100L, stranger)
        );

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    private User user(Long id, String email, User.Role role) {
        User u = new User();
        u.setId(id);
        u.setEmail(email);
        u.setRole(role);
        u.setFirstName("Иван");
        u.setLastName("Тестов");
        return u;
    }
}
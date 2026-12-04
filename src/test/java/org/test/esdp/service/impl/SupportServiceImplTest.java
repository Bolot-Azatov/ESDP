package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.SupportThread;
import org.test.esdp.model.ThreadMessage;
import org.test.esdp.model.User;
import org.test.esdp.repository.SupportThreadRepository;
import org.test.esdp.repository.ThreadMessageRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.EnrollmentService;
import org.test.esdp.service.NotificationService;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.startsWith;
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

    @Spy
    private Clock clock = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneId.of("Asia/Bishkek"));

    @Mock
    private NotificationService notificationService;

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
        verify(notificationService).notifyAdmins(eq("telegram.notify.question.new"), startsWith("/curator/questions/"));
        verify(notificationService, never()).notifyUser(any(), any(), any());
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
        verifyNoInteractions(notificationService);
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

    @Test
    void createThread_assignsCuratorAndTrimsText() {
        User student = user(1L, "student@test.local", User.Role.STUDENT);
        User curator = user(2L, "curator@test.local", User.Role.CURATOR);
        ModuleItem item = new ModuleItem();
        item.setTitle("Урок по сну");
        Enrollment enrollment = new Enrollment();
        enrollment.setAssignedCurator(curator);
        when(courseService.getVisibleItem(5L, 10L)).thenReturn(item);
        when(enrollmentService.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(enrollment));

        SupportThread thread = supportService.createThread(student, 5L, 10L, "  Вопрос  ");

        assertSame(curator, thread.getCurator());
        assertSame(student, thread.getStudent());
        assertEquals("Урок по сну", thread.getSubject());
        ArgumentCaptor<ThreadMessage> captor = ArgumentCaptor.forClass(ThreadMessage.class);
        verify(threadMessageRepository).save(captor.capture());
        assertEquals("Вопрос", captor.getValue().getMessage());
        verify(notificationService).notifyUser(eq(curator), eq("telegram.notify.question.new"), startsWith("/curator/questions/"));
        verify(notificationService, never()).notifyAdmins(any(), any());
    }

    @Test
    void createThread_withoutUserGives401() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> supportService.createThread(null, 5L, 10L, "Вопрос"));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        verifyNoInteractions(supportThreadRepository);
    }

    @Test
    void createThread_withoutAccessDoesNotSave() {
        User student = user(1L, "student@test.local", User.Role.STUDENT);
        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN)).when(accessService).checkAccess(student, 5L);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> supportService.createThread(student, 5L, 10L, "Вопрос"));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        verify(supportThreadRepository, never()).save(any());
    }

    @Test
    void createThread_emptyTextGivesError() {
        User student = user(1L, "student@test.local", User.Role.STUDENT);
        when(courseService.getVisibleItem(5L, 10L)).thenReturn(new ModuleItem());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> supportService.createThread(student, 5L, 10L, "   "));

        assertEquals("Сообщение не может быть пустым", ex.getMessage());
        verify(supportThreadRepository, never()).save(any());
    }

    @Test
    void reply_fromStudentWaitsForCurator() {
        User student = user(1L, "student@test.local", User.Role.STUDENT);
        SupportThread thread = thread(student, null, SupportThread.ThreadStatus.ANSWERED);
        when(supportThreadRepository.findById(100L)).thenReturn(Optional.of(thread));

        supportService.reply(100L, student, "Спасибо");

        assertEquals(SupportThread.ThreadStatus.WAITING_CURATOR, thread.getStatus());
        assertEquals(1, thread.getMessages().size());
        verify(supportThreadRepository).save(thread);
        verify(notificationService).notifyAdmins("telegram.notify.question.studentReply", "/curator/questions/100");
    }

    @Test
    void reply_fromStudentNotifiesAssignedCurator() {
        User student = user(1L, "student@test.local", User.Role.STUDENT);
        User curator = user(2L, "curator@test.local", User.Role.CURATOR);
        SupportThread thread = thread(student, curator, SupportThread.ThreadStatus.ANSWERED);
        when(supportThreadRepository.findById(100L)).thenReturn(Optional.of(thread));

        supportService.reply(100L, student, "Ещё вопрос");

        verify(notificationService).notifyUser(curator, "telegram.notify.question.studentReply", "/curator/questions/100");
        verify(notificationService, never()).notifyUser(eq(student), any(), any());
        verify(notificationService, never()).notifyAdmins(any(), any());
    }

    @Test
    void reply_fromCuratorMarksAnswered() {
        User student = user(1L, "student@test.local", User.Role.STUDENT);
        User curator = user(2L, "curator@test.local", User.Role.CURATOR);
        SupportThread thread = thread(student, curator, SupportThread.ThreadStatus.WAITING_CURATOR);
        when(supportThreadRepository.findById(100L)).thenReturn(Optional.of(thread));

        supportService.reply(100L, curator, "Ответ");

        assertEquals(SupportThread.ThreadStatus.ANSWERED, thread.getStatus());
        assertEquals(LocalDateTime.now(clock), thread.getUpdatedAt());
        verify(notificationService).notifyUser(student, "telegram.notify.question.curatorReply", "/cabinet/messages/100");
        verify(notificationService, never()).notifyUser(eq(curator), any(), any());
    }

    @Test
    void reply_emptyTextGivesError() {
        User student = user(1L, "student@test.local", User.Role.STUDENT);
        when(supportThreadRepository.findById(100L))
                .thenReturn(Optional.of(thread(student, null, SupportThread.ThreadStatus.ANSWERED)));

        assertThrows(IllegalArgumentException.class, () -> supportService.reply(100L, student, null));
        verify(threadMessageRepository, never()).save(any());
    }

    @Test
    void getForUser_withoutUserGives401() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> supportService.getForUser(100L, null));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    void getForUser_unknownThreadGives404() {
        when(supportThreadRepository.findById(99L)).thenReturn(Optional.empty());
        User student = user(1L, "student@test.local", User.Role.STUDENT);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> supportService.getForUser(99L, student));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void getForUser_allowsCuratorAndAdmin() {
        User student = user(1L, "student@test.local", User.Role.STUDENT);
        User curator = user(2L, "curator@test.local", User.Role.CURATOR);
        User admin = user(3L, "admin@test.local", User.Role.ADMIN);
        SupportThread thread = thread(student, curator, SupportThread.ThreadStatus.WAITING_CURATOR);
        when(supportThreadRepository.findById(100L)).thenReturn(Optional.of(thread));

        assertSame(thread, supportService.getForUser(100L, curator));
        assertSame(thread, supportService.getForUser(100L, admin));
        assertSame(thread, supportService.getForUser(100L, student));
    }

    @Test
    void getForUser_otherCuratorGets403() {
        User student = user(1L, "student@test.local", User.Role.STUDENT);
        User curator = user(2L, "curator@test.local", User.Role.CURATOR);
        User otherCurator = user(4L, "other@test.local", User.Role.CURATOR);
        when(supportThreadRepository.findById(100L))
                .thenReturn(Optional.of(thread(student, curator, SupportThread.ThreadStatus.WAITING_CURATOR)));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> supportService.getForUser(100L, otherCurator));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    void close_closesOpenThread() {
        User student = user(1L, "student@test.local", User.Role.STUDENT);
        SupportThread thread = thread(student, null, SupportThread.ThreadStatus.ANSWERED);
        when(supportThreadRepository.findById(100L)).thenReturn(Optional.of(thread));

        supportService.close(100L, student);

        assertEquals(SupportThread.ThreadStatus.CLOSED, thread.getStatus());
        verify(supportThreadRepository).save(thread);
    }

    @Test
    void close_alreadyClosedDoesNothing() {
        User student = user(1L, "student@test.local", User.Role.STUDENT);
        when(supportThreadRepository.findById(100L))
                .thenReturn(Optional.of(thread(student, null, SupportThread.ThreadStatus.CLOSED)));

        supportService.close(100L, student);

        verify(supportThreadRepository, never()).save(any());
    }

    @Test
    void studentThreads_withoutUserAreEmpty() {
        assertTrue(supportService.getStudentThreads(null, 0, 20).isEmpty());
        assertTrue(supportService.getCuratorThreads(null, 0, 20).isEmpty());
        verifyNoInteractions(supportThreadRepository);
    }

    @Test
    void studentThreads_tooBigPageGoesToLastPage() {
        User student = user(1L, "student@test.local", User.Role.STUDENT);
        Page<SupportThread> tooFar = new PageImpl<>(Collections.emptyList(), PageRequest.of(5, 20), 30);
        Page<SupportThread> last = new PageImpl<>(List.of(new SupportThread()), PageRequest.of(1, 20), 30);
        when(supportThreadRepository.findByStudentIdOrderByUpdatedAtDescIdDesc(1L, PageRequest.of(5, 20))).thenReturn(tooFar);
        when(supportThreadRepository.findByStudentIdOrderByUpdatedAtDescIdDesc(1L, PageRequest.of(1, 20))).thenReturn(last);

        assertSame(last, supportService.getStudentThreads(student, 5, 20));
    }

    @Test
    void curatorThreads_adminSeesAllCuratorSeesOwn() {
        User curator = user(2L, "curator@test.local", User.Role.CURATOR);
        User admin = user(3L, "admin@test.local", User.Role.ADMIN);
        Page<SupportThread> all = new PageImpl<>(List.of(new SupportThread()), PageRequest.of(0, 20), 1);
        Page<SupportThread> own = new PageImpl<>(List.of(new SupportThread()), PageRequest.of(0, 20), 1);
        when(supportThreadRepository.findAllPage(SupportThread.ThreadStatus.WAITING_CURATOR, PageRequest.of(0, 20))).thenReturn(all);
        when(supportThreadRepository.findCuratorPage(2L, SupportThread.ThreadStatus.WAITING_CURATOR, PageRequest.of(0, 20))).thenReturn(own);

        assertSame(all, supportService.getCuratorThreads(admin, -1, 20));
        assertSame(own, supportService.getCuratorThreads(curator, 0, 20));
    }

    @Test
    void curatorThreadsByStatus_adminSeesAllCuratorSeesOwn() {
        User curator = user(2L, "curator@test.local", User.Role.CURATOR);
        User admin = user(3L, "admin@test.local", User.Role.ADMIN);
        Page<SupportThread> all = new PageImpl<>(List.of(new SupportThread()), PageRequest.of(0, 20), 1);
        Page<SupportThread> own = new PageImpl<>(List.of(new SupportThread()), PageRequest.of(0, 20), 1);
        when(supportThreadRepository.findByStatusOrderByUpdatedAtDescIdDesc(
                SupportThread.ThreadStatus.CLOSED, PageRequest.of(0, 20))).thenReturn(all);
        when(supportThreadRepository.findByCuratorIdAndStatusOrderByUpdatedAtDescIdDesc(
                2L, SupportThread.ThreadStatus.WAITING_CURATOR, PageRequest.of(0, 20))).thenReturn(own);

        assertSame(all, supportService.getCuratorThreads(admin, SupportThread.ThreadStatus.CLOSED, -1, 20));
        assertSame(own, supportService.getCuratorThreads(curator, SupportThread.ThreadStatus.WAITING_CURATOR, 0, 20));
    }

    @Test
    void curatorThreadsByStatus_tooBigPageGoesToLastPage() {
        User curator = user(2L, "curator@test.local", User.Role.CURATOR);
        Page<SupportThread> empty = new PageImpl<>(List.of(), PageRequest.of(7, 20), 25);
        Page<SupportThread> last = new PageImpl<>(List.of(new SupportThread()), PageRequest.of(1, 20), 25);
        when(supportThreadRepository.findByCuratorIdAndStatusOrderByUpdatedAtDescIdDesc(
                2L, SupportThread.ThreadStatus.CLOSED, PageRequest.of(7, 20))).thenReturn(empty);
        when(supportThreadRepository.findByCuratorIdAndStatusOrderByUpdatedAtDescIdDesc(
                2L, SupportThread.ThreadStatus.CLOSED, PageRequest.of(1, 20))).thenReturn(last);

        assertSame(last, supportService.getCuratorThreads(curator, SupportThread.ThreadStatus.CLOSED, 7, 20));
    }

    @Test
    void curatorThreadsByStatus_withoutStatusUsesOldOrder() {
        User curator = user(2L, "curator@test.local", User.Role.CURATOR);
        Page<SupportThread> own = new PageImpl<>(List.of(new SupportThread()), PageRequest.of(0, 20), 1);
        when(supportThreadRepository.findCuratorPage(2L, SupportThread.ThreadStatus.WAITING_CURATOR, PageRequest.of(0, 20))).thenReturn(own);

        assertSame(own, supportService.getCuratorThreads(curator, null, 0, 20));
        assertTrue(supportService.getCuratorThreads(null, SupportThread.ThreadStatus.CLOSED, 0, 20).isEmpty());
    }

    @Test
    void countAnsweredReturnsAnsweredThreadsOfStudent() {
        User student = user(1L, "student@test.local", User.Role.STUDENT);
        when(supportThreadRepository.countByStudentIdAndStatus(1L, SupportThread.ThreadStatus.ANSWERED)).thenReturn(2L);

        assertEquals(2L, supportService.countAnswered(student));
    }

    @Test
    void countAnsweredWithoutStudentIsZero() {
        assertEquals(0L, supportService.countAnswered(null));
    }

    private SupportThread thread(User student, User curator, SupportThread.ThreadStatus status) {
        SupportThread thread = new SupportThread();
        thread.setId(100L);
        thread.setStudent(student);
        thread.setCurator(curator);
        thread.setStatus(status);
        return thread;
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
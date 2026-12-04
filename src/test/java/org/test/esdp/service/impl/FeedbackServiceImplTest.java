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
import org.springframework.data.domain.Sort;
import org.test.esdp.dto.FeedbackForm;
import org.test.esdp.model.FeedbackMessage;
import org.test.esdp.repository.FeedbackMessageRepository;
import org.test.esdp.service.NotificationService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FeedbackServiceImplTest {

    @Mock
    private FeedbackMessageRepository feedbackMessageRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private FeedbackServiceImpl feedbackService;

    @Test
    void saveTrimsAndNormalizesFields() {
        FeedbackForm form = new FeedbackForm();
        form.setName("  Гульмира  ");
        form.setEmail("  GULMIRA@TEST.COM  ");
        form.setMessage("  Хочу узнать больше о курсах.  ");

        feedbackService.save(form);

        ArgumentCaptor<FeedbackMessage> captor = ArgumentCaptor.forClass(FeedbackMessage.class);
        verify(feedbackMessageRepository).save(captor.capture());

        FeedbackMessage saved = captor.getValue();
        assertEquals("Гульмира", saved.getName());
        assertEquals("gulmira@test.com", saved.getEmail());
        assertEquals("Хочу узнать больше о курсах.", saved.getMessage());
        verify(notificationService).notifyAdmins("telegram.notify.feedback.new", "/admin/feedback");
    }

    @Test
    void findPageClampsOutOfBoundsPage() {
        Sort sort = Sort.by("createdAt").descending().and(Sort.by("id").descending());
        PageRequest pageRequest5 = PageRequest.of(5, 10, sort);
        PageRequest pageRequest0 = PageRequest.of(0, 10, sort);

        Page<FeedbackMessage> outOfBounds = new PageImpl<>(List.of(), pageRequest5, 5);
        Page<FeedbackMessage> validPage = new PageImpl<>(List.of(new FeedbackMessage()), pageRequest0, 5);

        when(feedbackMessageRepository.findAll(pageRequest5)).thenReturn(outOfBounds);
        when(feedbackMessageRepository.findAll(pageRequest0)).thenReturn(validPage);

        Page<FeedbackMessage> result = feedbackService.findPage(5, 10);

        assertEquals(1, result.getContent().size());
        assertEquals(0, result.getNumber());
    }

    @Test
    void findPageHandlesNegativePageNumber() {
        Sort sort = Sort.by("createdAt").descending().and(Sort.by("id").descending());
        PageRequest pageRequest0 = PageRequest.of(0, 10, sort);
        Page<FeedbackMessage> validPage = new PageImpl<>(List.of(new FeedbackMessage()), pageRequest0, 1);

        when(feedbackMessageRepository.findAll(pageRequest0)).thenReturn(validPage);

        Page<FeedbackMessage> result = feedbackService.findPage(-1, 10);

        assertEquals(0, result.getNumber());
    }
}
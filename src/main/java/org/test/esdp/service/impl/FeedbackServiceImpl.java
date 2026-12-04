package org.test.esdp.service.impl;

import org.test.esdp.util.LogMasks;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.test.esdp.dto.FeedbackForm;
import org.test.esdp.model.FeedbackMessage;
import org.test.esdp.repository.FeedbackMessageRepository;
import org.test.esdp.service.FeedbackService;
import org.test.esdp.service.NotificationService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackMessageRepository feedbackMessageRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public void save(FeedbackForm feedbackForm) {
        String cleanName = feedbackForm.getName().trim();
        String cleanEmail = feedbackForm.getEmail().trim().toLowerCase();
        String cleanMessage = feedbackForm.getMessage().trim();

        FeedbackMessage feedbackFormToSave = FeedbackMessage.builder()
                .name(cleanName)
                .email(cleanEmail)
                .message(cleanMessage)
                .build();

        feedbackMessageRepository.save(feedbackFormToSave);
        notificationService.notifyAdmins("telegram.notify.feedback.new", "/admin/feedback");
        log.info("Сохранено сообщение обратной связи от: {}", LogMasks.maskEmail(cleanEmail));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FeedbackMessage> findPage(int page, int size) {
        Page<FeedbackMessage> messages = loadPage(Math.max(page, 0), size);
        if (messages.getTotalPages() > 0 && messages.getNumber() >= messages.getTotalPages()) {
            messages = loadPage(messages.getTotalPages() - 1, size);
        }
        return messages;
    }

    private Page<FeedbackMessage> loadPage(int page, int size) {
        return feedbackMessageRepository.findAll(
                PageRequest.of(page, size, Sort.by("createdAt").descending().and(Sort.by("id").descending())));
    }

}

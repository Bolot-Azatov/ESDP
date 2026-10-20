package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ItemCompletion;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.repository.ItemCompletionRepository;
import org.test.esdp.service.ProgressService;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ProgressServiceImpl implements ProgressService {

    private final ItemCompletionRepository itemCompletionRepository;

    @Override
    @Transactional
    public void completeItem(Enrollment enrollment, ModuleItem item) {
        ItemCompletion completion = itemCompletionRepository
                .findByEnrollmentIdAndModuleItemId(enrollment.getId(), item.getId())
                .orElseGet(() -> ItemCompletion.builder()
                        .enrollment(enrollment)
                        .moduleItem(item)
                        .build());

        if (Boolean.TRUE.equals(completion.getIsCompleted())) {
            return;
        }

        completion.setIsCompleted(true);
        completion.setCompletedAt(LocalDateTime.now());
        itemCompletionRepository.save(completion);
    }
}

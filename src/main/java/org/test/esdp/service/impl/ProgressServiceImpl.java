package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ItemCompletion;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.repository.ItemCompletionRepository;
import org.test.esdp.service.ProgressService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ProgressServiceImpl implements ProgressService {

    private final ItemCompletionRepository itemCompletionRepository;
    private final EnrollmentRepository enrollmentRepository;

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

    @Transactional(readOnly = true)
    @Override
    public ModuleItem getLastOpenedItem(Enrollment enrollment, CourseStructure structure) {
        List<ModuleItem> items = structure.allItems();

        if (items.isEmpty()) {
            return null;
        }

        ModuleItem lastOpenedItem = enrollment.getLastOpenedItem();

        if (lastOpenedItem != null) {
            for (ModuleItem item : items) {
                if (Objects.equals(
                        item.getId(),
                        lastOpenedItem.getId()
                )) {
                    return item;
                }
            }
        }

        return items.get(0);
    }

    @Transactional
    @Override
    public void markOpened(Enrollment enrollment, ModuleItem item) {
        enrollment.setLastOpenedItem(item);
        enrollmentRepository.save(enrollment);
    }

    @Transactional(readOnly = true)
    @Override
    public ModuleItem getNextItem(CourseStructure structure, ModuleItem item) {
        List<ModuleItem> items = structure.allItems();

        if (item == null) {
            return null;
        }

        for (int i = 0; i < items.size(); i++) {
            if (Objects.equals(items.get(i).getId(), item.getId())) {

                if (i + 1 < items.size()) {
                    return items.get(i + 1);
                }

                return null;
            }
        }

        return null;
    }

}

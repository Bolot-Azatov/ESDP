package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.ModuleView;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ItemCompletion;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.repository.CertificateRepository;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.repository.ItemCompletionRepository;
import org.test.esdp.service.CertificateService;
import org.test.esdp.service.ProgressService;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProgressServiceImpl implements ProgressService {

    private final ItemCompletionRepository itemCompletionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CertificateService certificateService;
    private final CertificateRepository certificateRepository;
    private final Clock clock;

    @Override
    @Transactional
    public void completeItem(Enrollment enrollment, ModuleItem item) {

        enrollmentRepository.findByIdForUpdate(enrollment.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Зачисление не найдено")
                );

        ItemCompletion completion = itemCompletionRepository
                .findByEnrollmentIdAndModuleItemId(
                        enrollment.getId(),
                        item.getId()
                )
                .orElseGet(() -> ItemCompletion.builder()
                        .enrollment(enrollment)
                        .moduleItem(item)
                        .build());


        if (Boolean.TRUE.equals(completion.getIsCompleted())) {

            certificateService.issueIfCompleted(enrollment);
            return;
        }

        completion.setIsCompleted(true);
        completion.setCompletedAt(LocalDateTime.now(clock));

        itemCompletionRepository.saveAndFlush(completion);

        certificateService.issueIfCompleted(enrollment);
    }


    @Override
    @Transactional(readOnly = true)
    public int getProgressPercent(Enrollment enrollment, CourseStructure structure) {
        long completed = itemCompletionRepository.countCompletedMandatory(enrollment.getId());
        int total = structure.mandatoryCount();
        if (total == 0) {
            return 0;
        }

        return (int) (completed * 100 / total);
    }

    @Override
    @Transactional(readOnly = true)
    public ModuleItem getLastOpenedItem(Enrollment enrollment, CourseStructure structure) {
        List<ModuleItem> items = structure.allItems();

        if (items.isEmpty()) {
            return null;
        }

        ModuleItem lastOpenedItem = enrollment.getLastOpenedItem();

        if (lastOpenedItem != null) {
            for (ModuleItem item : items) {
                if (Objects.equals(item.getId(), lastOpenedItem.getId())) {
                    return item;
                }
            }
        }

        return items.get(0);
    }

    @Override
    @Transactional
    public void markOpened(Enrollment enrollment, ModuleItem item) {
        enrollment.setLastOpenedItem(item);
        enrollmentRepository.save(enrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public ModuleItem getNextItem(CourseStructure structure, ModuleItem item) {
        if (item == null) {
            return null;
        }

        List<ModuleItem> items = structure.allItems();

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

    @Override
    @Transactional(readOnly = true)
    public Set<Long> getCompletedItemIds(Long enrollmentId) {
        if (enrollmentId == null) {
            return Set.of();
        }
        return itemCompletionRepository.findByEnrollmentIdAndIsCompletedTrue(enrollmentId).stream()
                .map(completion -> completion.getModuleItem().getId())
                .collect(Collectors.toSet());
    }

    @Override
    @Transactional(readOnly = true)
    public Set<Long> getCompletedIds(Long enrollmentId) {
        return getCompletedItemIds(enrollmentId);
    }

    @Override
    @Transactional(readOnly = true)
    public int countCompletedModules(Enrollment enrollment, CourseStructure structure) {
        if (enrollment == null || structure == null) {
            return 0;
        }

        Set<Long> completedIds = getCompletedItemIds(enrollment.getId());
        int count = 0;

        for (ModuleView module : structure.getModules()) {
            int mandatory = 0;
            boolean allDone = true;
            for (ModuleItem item : module.getItems()) {
                if (!Boolean.TRUE.equals(item.getIsMandatory())) {
                    continue;
                }
                mandatory++;
                if (!completedIds.contains(item.getId())) {
                    allDone = false;
                }
            }

            if (mandatory > 0 && allDone) {
                count++;
            }
        }

        return count;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasCertificate(Enrollment enrollment) {
        return certificateRepository.findByEnrollmentId(enrollment.getId()).isPresent();
    }
}

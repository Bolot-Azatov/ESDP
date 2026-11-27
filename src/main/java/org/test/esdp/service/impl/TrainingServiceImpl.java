package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.ModuleView;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.NeuroTrainingLog;
import org.test.esdp.model.User;
import org.test.esdp.repository.NeuroTrainingLogRepository;
import org.test.esdp.service.*;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TrainingServiceImpl implements TrainingService {

    private final NeuroTrainingLogRepository neuroTrainingLogRepository;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final ProgressService progressService;
    private final AccessService accessService;

    @Override
    @Transactional
    public void saveResult(User user, Long courseId, Long itemId, int timeMs, int mistakes) {
        if (user == null || itemId == null) {
            return;
        }

        ModuleItem item = courseService.getVisibleItem(courseId, itemId);
        if (item.getItemType() != ModuleItem.ItemType.NEURO_TRAINING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Элемент не является нейротренировкой");
        }

        if (timeMs < 1000) {
            timeMs = 1000;
        }
        if (mistakes < 0) {
            mistakes = 0;
        }

        double accuracy = (25.0 / (25.0 + mistakes)) * 100.0;
        double roundedAccuracy = Math.round(accuracy * 10.0) / 10.0;

        NeuroTrainingLog log = NeuroTrainingLog.builder()
                .user(user)
                .moduleItem(item)
                .score(25)
                .reactionTimeMs(timeMs)
                .accuracyPercentage(roundedAccuracy)
                .build();

        neuroTrainingLogRepository.save(log);

        Optional<Enrollment> enrollmentOpt = enrollmentService.findByUserIdAndCourseId(user.getId(), courseId);
        if (enrollmentOpt.isPresent()) {
            progressService.completeItem(enrollmentOpt.get(), item);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<NeuroTrainingLog> getLastResult(User user, Long itemId) {
        if (user == null || itemId == null) {
            return Optional.empty();
        }
        return neuroTrainingLogRepository.findFirstByUserIdAndModuleItemIdOrderByCreatedAtDesc(user.getId(), itemId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<NeuroTrainingLog> getBestResult(User user, Long itemId) {
        if (user == null || itemId == null) {
            return Optional.empty();
        }
        return neuroTrainingLogRepository.findFirstByUserIdAndModuleItemIdOrderByReactionTimeMsAsc(user.getId(), itemId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NeuroTrainingLog> getHistory(User user, int page, int size) {
        if (user == null) {
            return Page.empty();
        }
        if (page < 0) {
            page = 0;
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<NeuroTrainingLog> result = neuroTrainingLogRepository.findByUserIdOrderByCreatedAtDesc(user.getId(), pageable);

        if (result.getTotalPages() > 0 && page >= result.getTotalPages()) {
            pageable = PageRequest.of(result.getTotalPages() - 1, size);
            result = neuroTrainingLogRepository.findByUserIdOrderByCreatedAtDesc(user.getId(), pageable);
        }

        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<NeuroTrainingLog> getBestOverall(User user) {
        if (user == null) {
            return Optional.empty();
        }
        return neuroTrainingLogRepository.findFirstByUserIdOrderByReactionTimeMsAsc(user.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<NeuroTrainingLog> getLastAttempts(User user) {
        if (user == null || user.getId() == null) {
            return List.of();
        }

        // Different trainers can have different times: do not mix them on one chart.
        Optional<NeuroTrainingLog> last = neuroTrainingLogRepository
                .findFirstByUserIdOrderByCreatedAtDesc(user.getId());
        if (last.isEmpty()) {
            return List.of();
        }

        Long itemId = last.get().getModuleItem().getId();
        List<NeuroTrainingLog> attempts = new ArrayList<>(
                neuroTrainingLogRepository.findByUserIdAndModuleItemIdOrderByCreatedAtDesc(
                        user.getId(), itemId, PageRequest.of(0, 10)).getContent()
        );
        attempts.removeIf(attempt -> attempt.getReactionTimeMs() == null
                || attempt.getReactionTimeMs() <= 0);
        Collections.reverse(attempts); // old -> new for the left-to-right chart
        return attempts;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ModuleItem> findFirstTrainingItem(User user) {
        if (user == null) {
            return Optional.empty();
        }

        List<Enrollment> enrollments = accessService.getActiveEnrollments(user);
        for (Enrollment enrollment : enrollments) {
            CourseStructure structure = courseService.getStructure(enrollment.getCourse().getId());
            for (ModuleView moduleView : structure.getModules()) {
                for (ModuleItem item : moduleView.getItems()) {
                    if (item.getItemType() == ModuleItem.ItemType.NEURO_TRAINING && Boolean.TRUE.equals(item.getIsActive())) {
                        return Optional.of(item);
                    }
                }
            }
        }

        return Optional.empty();
    }
}
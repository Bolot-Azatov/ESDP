package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.NeuroTrainingLog;
import org.test.esdp.model.User;
import org.test.esdp.repository.NeuroTrainingLogRepository;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.EnrollmentService;
import org.test.esdp.service.ProgressService;
import org.test.esdp.service.TrainingService;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TrainingServiceImpl implements TrainingService {

    private final NeuroTrainingLogRepository neuroTrainingLogRepository;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final ProgressService progressService;

    @Override
    @Transactional
    public void saveResult(User user, Long courseId, Long itemId, int timeMs, int mistakes) {
        if (user == null || itemId == null) {
            return;
        }

        ModuleItem item = courseService.getItem(itemId);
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
}
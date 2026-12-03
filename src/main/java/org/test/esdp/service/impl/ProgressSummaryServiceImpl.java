package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.ModuleProgressView;
import org.test.esdp.dto.ModuleView;
import org.test.esdp.dto.ProgressSummary;
import org.test.esdp.dto.RitualWeekView;
import org.test.esdp.dto.StateWeekView;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.PracticeSubmission;
import org.test.esdp.model.User;
import org.test.esdp.repository.PracticeSubmissionRepository;
import org.test.esdp.repository.QuizAttemptRepository;
import org.test.esdp.repository.StateAssessmentRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.EnrollmentService;
import org.test.esdp.service.ProgressService;
import org.test.esdp.service.ProgressSummaryService;
import org.test.esdp.service.RitualService;
import org.test.esdp.service.StateService;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProgressSummaryServiceImpl implements ProgressSummaryService {

    private static final int WEEK_DAYS = 7;
    private static final int STATE_WEEKS = 8;

    private final AccessService accessService;
    private final EnrollmentService enrollmentService;
    private final CourseService courseService;
    private final ProgressService progressService;
    private final PracticeSubmissionRepository practiceSubmissionRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final RitualService ritualService;
    private final StateService stateService;
    private final StateAssessmentRepository stateAssessmentRepository;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public ProgressSummary build(User user, Long courseId) {
        accessService.checkAccess(user, courseId);

        Enrollment enrollment = enrollmentService.findByUserIdAndCourseId(user.getId(), courseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Зачисление на курс не найдено"));

        CourseStructure structure = courseService.getStructure(courseId);

        ProgressSummary.ProgressSummaryBuilder summary = ProgressSummary.builder();

        if (structure.mandatoryCount() > 0) {
            summary.learningPercent(progressService.getProgressPercent(enrollment, structure));
        }

        Set<Long> completedIds = progressService.getCompletedItemIds(enrollment.getId());
        List<ModuleProgressView> modules = new ArrayList<>();
        for (ModuleView module : structure.getModules()) {
            int done = 0;
            int total = 0;
            for (ModuleItem item : module.getItems()) {
                if (!Boolean.TRUE.equals(item.getIsMandatory())) {
                    continue;
                }
                total++;
                if (completedIds.contains(item.getId())) {
                    done++;
                }
            }
            modules.add(new ModuleProgressView(module.getModule(), module.getNumber(), done, total));
        }
        summary.modules(modules);

        Set<Long> practiceIds = itemIds(structure, ModuleItem.ItemType.PRACTICE);
        int approved = (int) practiceSubmissionRepository
                .findItemIdsByStatus(enrollment.getId(), PracticeSubmission.ReviewStatus.APPROVED).stream()
                .filter(practiceIds::contains)
                .count();
        summary.practiceApproved(approved).practiceTotal(practiceIds.size());
        if (!practiceIds.isEmpty()) {
            summary.practicePercent(approved * 100 / practiceIds.size());
        }

        Set<Long> quizIds = itemIds(structure, ModuleItem.ItemType.CONTROL);
        List<Integer> bestPercents = quizAttemptRepository.findBestPercentByItem(enrollment.getId()).stream()
                .filter(row -> quizIds.contains((Long) row[0]))
                .map(row -> ((Number) row[1]).intValue())
                .toList();
        summary.quizTaken(bestPercents.size()).quizTotal(quizIds.size());
        if (!bestPercents.isEmpty()) {
            summary.quizPercent((int) Math.round(bestPercents.stream().mapToInt(Integer::intValue).average().orElse(0)));
        }

        List<RitualWeekView> rituals = ritualService.getWeekSummary(user).stream()
                .filter(ritual -> courseId.equals(ritual.getCourseId()))
                .toList();
        int ritualDone = rituals.stream().mapToInt(RitualWeekView::getCompletedCount).sum();
        int ritualPlanned = rituals.stream().mapToInt(RitualWeekView::getTargetFrequency).sum();
        summary.ritualDone(ritualDone).ritualPlanned(ritualPlanned);
        if (ritualPlanned > 0) {
            summary.ritualPercent(Math.min(100, ritualDone * 100 / ritualPlanned));
        }

        LocalDate today = LocalDate.now(clock);
        summary.stateCurrent(stateService.getAverageScore(user, today.minusDays(WEEK_DAYS - 1), today));
        stateAssessmentRepository.findFirstByUserIdOrderByAssessmentDateAsc(user.getId())
                .map(first -> stateService.getAverageScore(user, first.getAssessmentDate(),
                        first.getAssessmentDate().plusDays(WEEK_DAYS - 1)))
                .ifPresent(summary::stateFirst);

        List<StateWeekView> weeks = new ArrayList<>();
        boolean hasScores = false;
        for (int i = STATE_WEEKS - 1; i >= 0; i--) {
            LocalDate to = today.minusDays((long) i * WEEK_DAYS);
            LocalDate from = to.minusDays(WEEK_DAYS - 1);
            Double average = stateService.getAverageScore(user, from, to);
            if (average != null) {
                hasScores = true;
            }
            weeks.add(new StateWeekView(from, to, average));
        }
        if (hasScores) {
            summary.stateWeeks(weeks);
        } else {
            summary.stateWeeks(new ArrayList<>());
        }

        return summary.build();
    }

    private Set<Long> itemIds(CourseStructure structure, ModuleItem.ItemType type) {
        return structure.allItems().stream()
                .filter(item -> item.getItemType() == type)
                .map(ModuleItem::getId)
                .collect(Collectors.toSet());
    }
}

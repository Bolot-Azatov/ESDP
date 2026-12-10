package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.ModuleView;
import org.test.esdp.dto.TodayTaskView;
import org.test.esdp.model.*;
import org.test.esdp.repository.NeuroRitualLogRepository;
import org.test.esdp.repository.NeuroRitualRepository;
import org.test.esdp.repository.PracticeSubmissionRepository;
import org.test.esdp.repository.StateAssessmentRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.ProgressService;
import org.test.esdp.service.TodayService;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TodayServiceImpl implements TodayService {

    private final AccessService accessService;
    private final CourseService courseService;
    private final ProgressService progressService;
    private final NeuroRitualRepository neuroRitualRepository;
    private final NeuroRitualLogRepository neuroRitualLogRepository;
    private final StateAssessmentRepository stateAssessmentRepository;
    private final PracticeSubmissionRepository practiceSubmissionRepository;
    private final MessageSourceAccessor messages;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public List<TodayTaskView> getTasks(User user) {
        List<TodayTaskView> tasks = new ArrayList<>();
        if (user == null) {
            return tasks;
        }

        List<Enrollment> enrollments = accessService.getActiveEnrollments(user);
        if (enrollments.isEmpty()) {
            return tasks;
        }

        LocalDate today = LocalDate.now(clock);

        // Структура каждого курса берётся один раз и дальше используется везде (SCRUM-614)
        Map<Long, CourseStructure> structures = new HashMap<>();
        for (Enrollment enrollment : enrollments) {
            Long courseId = enrollment.getCourse().getId();
            if (!structures.containsKey(courseId)) {
                structures.put(courseId, courseService.getStructure(courseId));
            }
        }

        Enrollment mainEnrollment = enrollments.get(0);
        CourseStructure structure = structures.get(mainEnrollment.getCourse().getId());
        List<ModuleItem> allItems = structure.allItems();
        Set<Long> completedIds = progressService.getCompletedItemIds(mainEnrollment.getId());

        ModuleItem nextItem = null;
        for (ModuleItem item : allItems) {
            if (!completedIds.contains(item.getId())) {
                nextItem = item;
                break;
            }
        }

        if (nextItem != null) {
            String lessonText = messages.getMessage("cabinet.today.continueLesson", new Object[]{nextItem.getTitle()});
            tasks.add(new TodayTaskView(lessonText, "/learn/" + mainEnrollment.getCourse().getId() + "/lessons/" + nextItem.getId(), false));
        }

        addRitualTasks(tasks, user, enrollments, structures, today);

        Optional<StateAssessment> stateOpt = stateAssessmentRepository.findByUserIdAndAssessmentDate(user.getId(), today);
        if (stateOpt.isEmpty()) {
            String stateText = messages.getMessage("cabinet.today.state");
            tasks.add(new TodayTaskView(stateText, "/cabinet/state", false));
        } else {
            String stateText = messages.getMessage("cabinet.today.stateDone");
            tasks.add(new TodayTaskView(stateText, "/cabinet/state", true));
        }

        addRevisionTasks(tasks, enrollments);

        return tasks;
    }

    // Ритуалы всех курсов и отметки за сегодня загружаются двумя запросами, а не двумя на каждый ритуал
    private void addRitualTasks(List<TodayTaskView> tasks, User user, List<Enrollment> enrollments,
                                Map<Long, CourseStructure> structures, LocalDate today) {
        List<Long> ritualItemIds = new ArrayList<>();
        for (Enrollment enrollment : enrollments) {
            for (ModuleView mv : structures.get(enrollment.getCourse().getId()).getModules()) {
                for (ModuleItem item : mv.getItems()) {
                    if (item.getItemType() == ModuleItem.ItemType.NEURO_RITUAL) {
                        ritualItemIds.add(item.getId());
                    }
                }
            }
        }
        if (ritualItemIds.isEmpty()) {
            return;
        }

        Map<Long, NeuroRitual> ritualsByItemId = new HashMap<>();
        for (NeuroRitual ritual : neuroRitualRepository.findByModuleItemIdIn(ritualItemIds)) {
            ritualsByItemId.putIfAbsent(ritual.getModuleItem().getId(), ritual);
        }
        if (ritualsByItemId.isEmpty()) {
            return;
        }

        Set<Long> doneTodayIds = new HashSet<>();
        for (NeuroRitualLog log : neuroRitualLogRepository.findByUserIdAndLogDateBetween(user.getId(), today, today)) {
            doneTodayIds.add(log.getRitual().getId());
        }

        Set<Long> seenRitualIds = new HashSet<>();
        for (Enrollment enrollment : enrollments) {
            for (ModuleView mv : structures.get(enrollment.getCourse().getId()).getModules()) {
                for (ModuleItem item : mv.getItems()) {
                    NeuroRitual ritual = ritualsByItemId.get(item.getId());
                    if (ritual == null || !seenRitualIds.add(ritual.getId())) {
                        continue;
                    }

                    String ritualUrl = "/learn/" + enrollment.getCourse().getId() + "/lessons/" + item.getId();
                    if (doneTodayIds.contains(ritual.getId())) {
                        String ritualText = messages.getMessage("cabinet.today.ritualDone", new Object[]{ritual.getTitle()});
                        tasks.add(new TodayTaskView(ritualText, ritualUrl, true));
                    } else {
                        String ritualText = messages.getMessage("cabinet.today.ritual", new Object[]{ritual.getTitle()});
                        tasks.add(new TodayTaskView(ritualText, ritualUrl, false));
                    }
                }
            }
        }
    }

    // Ответы на практики по всем курсам — одним запросом; задача, если последний ответ вернули на доработку
    private void addRevisionTasks(List<TodayTaskView> tasks, List<Enrollment> enrollments) {
        List<Long> enrollmentIds = new ArrayList<>();
        for (Enrollment enrollment : enrollments) {
            enrollmentIds.add(enrollment.getId());
        }

        Map<Long, List<PracticeSubmission>> submissionsByEnrollment = new HashMap<>();
        for (PracticeSubmission sub : practiceSubmissionRepository.findByEnrollmentIdInOrderByCreatedAtDesc(enrollmentIds)) {
            submissionsByEnrollment.computeIfAbsent(sub.getEnrollment().getId(), id -> new ArrayList<>()).add(sub);
        }

        for (Enrollment enrollment : enrollments) {
            Set<Long> seenItemIds = new HashSet<>();
            for (PracticeSubmission sub : submissionsByEnrollment.getOrDefault(enrollment.getId(), List.of())) {
                Long itemId = sub.getModuleItem().getId();
                if (!seenItemIds.add(itemId)) {
                    continue;
                }

                if (sub.getStatus() == PracticeSubmission.ReviewStatus.REVISION_NEEDED) {
                    String practiceText = messages.getMessage("cabinet.today.revision", new Object[]{sub.getModuleItem().getTitle()});
                    tasks.add(new TodayTaskView(practiceText, "/learn/" + enrollment.getCourse().getId() + "/lessons/" + itemId, false));
                }
            }
        }
    }
}

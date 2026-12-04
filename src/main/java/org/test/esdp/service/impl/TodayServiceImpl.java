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
import java.util.List;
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

        Enrollment mainEnrollment = enrollments.get(0);
        CourseStructure structure = courseService.getStructure(mainEnrollment.getCourse().getId());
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

        List<Long> seenRitualIds = new ArrayList<>();
        for (Enrollment enrollment : enrollments) {
            CourseStructure st = enrollment == mainEnrollment
                    ? structure
                    : courseService.getStructure(enrollment.getCourse().getId());
            for (ModuleView mv : st.getModules()) {
                for (ModuleItem item : mv.getItems()) {
                    if (item.getItemType() != ModuleItem.ItemType.NEURO_RITUAL) {
                        continue;
                    }

                    Optional<NeuroRitual> ritualOpt = neuroRitualRepository.findByModuleItemId(item.getId());
                    if (ritualOpt.isEmpty()) {
                        continue;
                    }

                    NeuroRitual ritual = ritualOpt.get();
                    if (seenRitualIds.contains(ritual.getId())) {
                        continue;
                    }
                    seenRitualIds.add(ritual.getId());

                    Optional<NeuroRitualLog> logOpt = neuroRitualLogRepository
                            .findByUserIdAndRitualIdAndLogDate(user.getId(), ritual.getId(), today);

                    String ritualUrl = "/learn/" + enrollment.getCourse().getId() + "/lessons/" + item.getId();
                    if (logOpt.isEmpty()) {
                        String ritualText = messages.getMessage("cabinet.today.ritual", new Object[]{ritual.getTitle()});
                        tasks.add(new TodayTaskView(ritualText, ritualUrl, false));
                    } else {
                        String ritualText = messages.getMessage("cabinet.today.ritualDone", new Object[]{ritual.getTitle()});
                        tasks.add(new TodayTaskView(ritualText, ritualUrl, true));
                    }
                }
            }
        }

        Optional<StateAssessment> stateOpt = stateAssessmentRepository.findByUserIdAndAssessmentDate(user.getId(), today);
        if (stateOpt.isEmpty()) {
            String stateText = messages.getMessage("cabinet.today.state");
            tasks.add(new TodayTaskView(stateText, "/cabinet/state", false));
        } else {
            String stateText = messages.getMessage("cabinet.today.stateDone");
            tasks.add(new TodayTaskView(stateText, "/cabinet/state", true));
        }

        for (Enrollment enrollment : enrollments) {
            List<PracticeSubmission> submissions = practiceSubmissionRepository.findByEnrollmentIdOrderByCreatedAtDesc(enrollment.getId());
            List<Long> seenItemIds = new ArrayList<>();

            for (PracticeSubmission sub : submissions) {
                Long itemId = sub.getModuleItem().getId();
                if (seenItemIds.contains(itemId)) {
                    continue;
                }
                seenItemIds.add(itemId);

                if (sub.getStatus() == PracticeSubmission.ReviewStatus.REVISION_NEEDED) {
                    String practiceText = messages.getMessage("cabinet.today.revision", new Object[]{sub.getModuleItem().getTitle()});
                    tasks.add(new TodayTaskView(practiceText, "/learn/" + enrollment.getCourse().getId() + "/lessons/" + itemId, false));
                }
            }
        }

        return tasks;
    }
}
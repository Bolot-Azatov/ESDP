package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.ModuleView;
import org.test.esdp.dto.RitualDayView;
import org.test.esdp.dto.RitualWeekView;
import org.test.esdp.model.*;
import org.test.esdp.repository.NeuroRitualLogRepository;
import org.test.esdp.repository.NeuroRitualRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.RitualService;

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
public class RitualServiceImpl implements RitualService {

    private final NeuroRitualRepository neuroRitualRepository;
    private final NeuroRitualLogRepository neuroRitualLogRepository;
    private final AccessService accessService;
    private final CourseService courseService;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public Optional<NeuroRitual> findByModuleItemId(Long itemId) {
        if (itemId == null) {
            return Optional.empty();
        }
        return neuroRitualRepository.findByModuleItemId(itemId);
    }

    @Override
    @Transactional(readOnly = true)
    public NeuroRitual getById(Long ritualId) {
        Optional<NeuroRitual> ritualOpt = neuroRitualRepository.findById(ritualId);
        if (ritualOpt.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ритуал не найден");
        }
        return ritualOpt.get();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isDoneToday(User user, Long ritualId) {
        if (user == null || ritualId == null) {
            return false;
        }
        Optional<NeuroRitualLog> logOpt = neuroRitualLogRepository
                .findByUserIdAndRitualIdAndLogDate(user.getId(), ritualId, LocalDate.now(clock));
        return logOpt.isPresent();
    }

    @Override
    public void markDone(User user, Long ritualId) {
        if (user == null || ritualId == null) {
            return;
        }

        LocalDate today = LocalDate.now(clock);
        Optional<NeuroRitualLog> existing = neuroRitualLogRepository
                .findByUserIdAndRitualIdAndLogDate(user.getId(), ritualId, today);
        if (existing.isPresent()) {
            return;
        }

        Optional<NeuroRitual> ritualOpt = neuroRitualRepository.findById(ritualId);
        if (ritualOpt.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ритуал не найден");
        }

        NeuroRitualLog log = NeuroRitualLog.builder()
                .user(user)
                .ritual(ritualOpt.get())
                .logDate(today)
                .isCompleted(true)
                .build();

        try {
            neuroRitualLogRepository.saveAndFlush(log);
        } catch (DataIntegrityViolationException e) {
            boolean saved = neuroRitualLogRepository
                    .findByUserIdAndRitualIdAndLogDate(user.getId(), ritualId, today)
                    .isPresent();
            if (!saved) {
                throw e;
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<RitualWeekView> getWeekSummary(User user) {
        List<RitualWeekView> result = new ArrayList<>();
        if (user == null) {
            return result;
        }

        List<Enrollment> enrollments = accessService.getActiveEnrollments(user);
        if (enrollments.isEmpty()) {
            return result;
        }

        LocalDate today = LocalDate.now(clock);
        LocalDate startOfWeek = today.with(java.time.DayOfWeek.MONDAY);
        LocalDate endOfWeek = startOfWeek.plusDays(6);

        // Структуры курсов, ритуалы и отметки за неделю загружаются заранее: число запросов
        // не растёт вместе с числом ритуалов (SCRUM-614)
        List<CourseStructure> structures = new ArrayList<>();
        List<Long> ritualItemIds = new ArrayList<>();
        for (Enrollment enrollment : enrollments) {
            CourseStructure structure = courseService.getStructure(enrollment.getCourse().getId());
            structures.add(structure);
            for (ModuleView moduleView : structure.getModules()) {
                for (ModuleItem item : moduleView.getItems()) {
                    if (item.getItemType() == ModuleItem.ItemType.NEURO_RITUAL) {
                        ritualItemIds.add(item.getId());
                    }
                }
            }
        }
        if (ritualItemIds.isEmpty()) {
            return result;
        }

        Map<Long, NeuroRitual> ritualsByItemId = new HashMap<>();
        for (NeuroRitual ritual : neuroRitualRepository.findByModuleItemIdIn(ritualItemIds)) {
            ritualsByItemId.putIfAbsent(ritual.getModuleItem().getId(), ritual);
        }
        if (ritualsByItemId.isEmpty()) {
            return result;
        }

        Map<Long, Set<LocalDate>> completedDatesByRitual = new HashMap<>();
        for (NeuroRitualLog log : neuroRitualLogRepository.findByUserIdAndLogDateBetween(user.getId(), startOfWeek, endOfWeek)) {
            if (Boolean.TRUE.equals(log.getIsCompleted())) {
                completedDatesByRitual.computeIfAbsent(log.getRitual().getId(), id -> new HashSet<>()).add(log.getLogDate());
            }
        }

        Set<Long> seenRitualIds = new HashSet<>();

        for (int e = 0; e < enrollments.size(); e++) {
            Enrollment enrollment = enrollments.get(e);
            Long courseId = enrollment.getCourse().getId();

            for (ModuleView moduleView : structures.get(e).getModules()) {
                for (ModuleItem item : moduleView.getItems()) {
                    NeuroRitual ritual = ritualsByItemId.get(item.getId());
                    if (ritual == null || !seenRitualIds.add(ritual.getId())) {
                        continue;
                    }

                    Set<LocalDate> completedDates = completedDatesByRitual.getOrDefault(ritual.getId(), Set.of());
                    List<RitualDayView> days = new ArrayList<>();
                    int completedCount = 0;
                    boolean doneToday = false;

                    for (int i = 0; i < 7; i++) {
                        LocalDate date = startOfWeek.plusDays(i);
                        boolean completedOnDate = completedDates.contains(date);

                        if (completedOnDate) {
                            completedCount++;
                        }
                        if (date.equals(today) && completedOnDate) {
                            doneToday = true;
                        }

                        days.add(new RitualDayView(
                                date,
                                formatShortDay(date),
                                completedOnDate,
                                date.equals(today),
                                date.isAfter(today)
                        ));
                    }

                    int targetFreq = ritual.getTargetFrequencyPerWeek() != null ? ritual.getTargetFrequencyPerWeek() : 7;

                    result.add(RitualWeekView.builder()
                            .ritualId(ritual.getId())
                            .courseId(courseId)
                            .courseTitle(enrollment.getCourse().getTitle())
                            .title(ritual.getTitle())
                            .instructions(ritual.getInstructions())
                            .targetFrequency(targetFreq)
                            .completedCount(completedCount)
                            .doneToday(doneToday)
                            .days(days)
                            .build());
                }
            }
        }

        return result;
    }

    private String formatShortDay(LocalDate date) {
        int dayOfWeek = date.getDayOfWeek().getValue();
        if (dayOfWeek == 1) return "Пн";
        if (dayOfWeek == 2) return "Вт";
        if (dayOfWeek == 3) return "Ср";
        if (dayOfWeek == 4) return "Чт";
        if (dayOfWeek == 5) return "Пт";
        if (dayOfWeek == 6) return "Сб";
        return "Вс";
    }
}
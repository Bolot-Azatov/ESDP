package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.StateComparisonView;
import org.test.esdp.dto.StateForm;
import org.test.esdp.dto.StatePeriodAverage;
import org.test.esdp.model.StateAssessment;
import org.test.esdp.model.StateScale;
import org.test.esdp.model.User;
import org.test.esdp.repository.StateAssessmentRepository;
import org.test.esdp.service.StateService;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StateServiceImpl implements StateService {

    private final StateAssessmentRepository stateAssessmentRepository;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public Optional<StateAssessment> getToday(User user) {
        if (user == null) {
            return Optional.empty();
        }
        return stateAssessmentRepository.findByUserIdAndAssessmentDate(user.getId(), LocalDate.now(clock));
    }

    @Override
    public void saveToday(User user, StateForm form) {
        if (user == null || form == null) {
            return;
        }

        LocalDate today = LocalDate.now(clock);
        Optional<StateAssessment> existingOpt = stateAssessmentRepository
                .findByUserIdAndAssessmentDate(user.getId(), today);

        StateAssessment assessment;
        if (existingOpt.isPresent()) {
            assessment = existingOpt.get();
        } else {
            assessment = StateAssessment.builder()
                    .user(user)
                    .assessmentDate(today)
                    .build();
        }
        applyForm(assessment, form);

        try {
            stateAssessmentRepository.saveAndFlush(assessment);
        } catch (DataIntegrityViolationException e) {
            Optional<StateAssessment> savedOpt = stateAssessmentRepository
                    .findByUserIdAndAssessmentDate(user.getId(), today);
            if (savedOpt.isEmpty()) {
                throw e;
            }
            StateAssessment saved = savedOpt.get();
            applyForm(saved, form);
            stateAssessmentRepository.save(saved);
        }
    }

    private void applyForm(StateAssessment assessment, StateForm form) {
        assessment.setEnergyLevel(form.getEnergyLevel());
        assessment.setMentalClarity(form.getMentalClarity());
        assessment.setStressLevel(form.getStressLevel());
        assessment.setSleepQuality(form.getSleepQuality());

        String notes = form.getNotes();
        if (notes != null && notes.isBlank()) {
            notes = null;
        } else if (notes != null) {
            notes = notes.trim();
        }
        assessment.setNotes(notes);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StateAssessment> getHistory(User user, int page, int size) {
        if (user == null) {
            return Page.empty();
        }
        if (page < 0) {
            page = 0;
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<StateAssessment> result = stateAssessmentRepository.findByUserIdOrderByAssessmentDateDesc(user.getId(), pageable);

        if (result.getTotalPages() > 0 && page >= result.getTotalPages()) {
            pageable = PageRequest.of(result.getTotalPages() - 1, size);
            result = stateAssessmentRepository.findByUserIdOrderByAssessmentDateDesc(user.getId(), pageable);
        }

        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public StateComparisonView getWeekComparison(User user) {
        if (user == null) {
            return new StateComparisonView(null, null);
        }

        LocalDate today = LocalDate.now(clock);
        LocalDate curFrom = today.minusDays(6);
        LocalDate prevTo = today.minusDays(7);
        LocalDate prevFrom = today.minusDays(13);

        List<StateAssessment> currentList = stateAssessmentRepository
                .findByUserIdAndAssessmentDateBetween(user.getId(), curFrom, today);
        List<StateAssessment> prevList = stateAssessmentRepository
                .findByUserIdAndAssessmentDateBetween(user.getId(), prevFrom, prevTo);

        StatePeriodAverage currentAvg = calculatePeriodAverage(currentList);
        StatePeriodAverage prevAvg = calculatePeriodAverage(prevList);

        return new StateComparisonView(currentAvg, prevAvg);
    }

    @Override
    @Transactional(readOnly = true)
    public Double getAverageScore(User user, LocalDate from, LocalDate to) {
        if (user == null || from == null || to == null) {
            return null;
        }
        List<StateAssessment> list = stateAssessmentRepository
                .findByUserIdAndAssessmentDateBetween(user.getId(), from, to);
        StatePeriodAverage avg = calculatePeriodAverage(list);
        if (avg == null) {
            return null;
        }
        return avg.getOverall();
    }

    private StatePeriodAverage calculatePeriodAverage(List<StateAssessment> list) {
        if (list == null || list.isEmpty()) {
            return null;
        }

        double sumEnergy = 0;
        double sumClarity = 0;
        double sumStress = 0;
        double sumSleep = 0;
        int count = list.size();

        for (StateAssessment sa : list) {
            sumEnergy += sa.getEnergyLevel();
            sumClarity += sa.getMentalClarity();
            sumStress += sa.getStressLevel();
            sumSleep += sa.getSleepQuality();
        }

        double avgEnergy = Math.round((sumEnergy / count) * 10.0) / 10.0;
        double avgClarity = Math.round((sumClarity / count) * 10.0) / 10.0;
        double avgStress = Math.round((sumStress / count) * 10.0) / 10.0;
        double avgSleep = Math.round((sumSleep / count) * 10.0) / 10.0;
        double overall = Math.round(((avgEnergy + avgClarity + StateScale.invert(avgStress) + avgSleep) / 4.0) * 10.0) / 10.0;

        return new StatePeriodAverage(avgEnergy, avgClarity, avgStress, avgSleep, overall, count);
    }
}
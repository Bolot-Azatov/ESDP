package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.StateForm;
import org.test.esdp.model.StateAssessment;
import org.test.esdp.model.User;
import org.test.esdp.repository.StateAssessmentRepository;
import org.test.esdp.service.StateService;

import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StateServiceImpl implements StateService {

    private final StateAssessmentRepository stateAssessmentRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<StateAssessment> getToday(User user) {
        if (user == null) {
            return Optional.empty();
        }
        return stateAssessmentRepository.findByUserIdAndAssessmentDate(user.getId(), LocalDate.now());
    }

    @Override
    @Transactional
    public void saveToday(User user, StateForm form) {
        if (user == null || form == null) {
            return;
        }

        LocalDate today = LocalDate.now();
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

        stateAssessmentRepository.save(assessment);
    }
}
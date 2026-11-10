package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.model.NeuroRitual;
import org.test.esdp.model.NeuroRitualLog;
import org.test.esdp.model.User;
import org.test.esdp.repository.NeuroRitualLogRepository;
import org.test.esdp.repository.NeuroRitualRepository;
import org.test.esdp.service.RitualService;

import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RitualServiceImpl implements RitualService {

    private final NeuroRitualRepository neuroRitualRepository;
    private final NeuroRitualLogRepository neuroRitualLogRepository;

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
                .findByUserIdAndRitualIdAndLogDate(user.getId(), ritualId, LocalDate.now());
        return logOpt.isPresent();
    }

    @Override
    @Transactional
    public void markDone(User user, Long ritualId) {
        if (user == null || ritualId == null) {
            return;
        }

        LocalDate today = LocalDate.now();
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

        neuroRitualLogRepository.save(log);
    }
}
package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.ModuleForm;
import org.test.esdp.dto.ModuleItemForm;
import org.test.esdp.model.Course;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.NeuroRitual;
import org.test.esdp.util.VideoUrls;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.repository.ModuleItemRepository;
import org.test.esdp.repository.ModuleRepository;
import org.test.esdp.repository.NeuroRitualRepository;
import org.test.esdp.service.AdminModuleService;
import org.test.esdp.service.DiagnosticService;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminModuleServiceImpl implements AdminModuleService {

    private final CourseRepository courseRepository;
    private final ModuleRepository moduleRepository;
    private final ModuleItemRepository moduleItemRepository;
    private final NeuroRitualRepository neuroRitualRepository;
    private final DiagnosticService diagnosticService;

    @Override
    @Transactional(readOnly = true)
    public Course getCourse(Long courseId) {
        return courseRepository.findById(courseId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Курс не найден")
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<Module> getModules(Long courseId) {
        return moduleRepository.findByCourseIdOrderByOrderIndexAscIdAsc(courseId);
    }

    @Override
    @Transactional(readOnly = true)
    public Module getModule(Long moduleId) {
        return moduleRepository.findById(moduleId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Модуль не найден")
        );
    }

    @Override
    @Transactional(readOnly = true)
    public int nextModuleNumber(Long courseId) {
        int last = 0;
        for (Module module : moduleRepository.findByCourseIdOrderByOrderIndexAscIdAsc(courseId)) {
            if (module.getOrderIndex() > last) {
                last = module.getOrderIndex();
            }
        }
        return last + 1;
    }

    @Override
    @Transactional
    public Module createModule(Long courseId, ModuleForm form) {
        Course course = getCourse(courseId);
        Module module = Module.builder()
                .course(course)
                .build();
        fillModule(module, form);
        Module savedModule = moduleRepository.save(module);
        log.info("В курс {} добавлен модуль {} «{}»", courseId, savedModule.getId(), savedModule.getTitle());
        return savedModule;
    }

    @Override
    @Transactional(readOnly = true)
    public ModuleForm toModuleForm(Long moduleId) {
        Module module = getModule(moduleId);
        ModuleForm form = new ModuleForm();
        form.setTitle(module.getTitle());
        form.setGoal(module.getGoal());
        form.setOrderIndex(module.getOrderIndex());
        return form;
    }

    @Override
    @Transactional
    public Module updateModule(Long moduleId, ModuleForm form) {
        Module module = getModule(moduleId);
        fillModule(module, form);
        moduleRepository.save(module);
        log.info("Модуль {} изменён: «{}», номер {}", moduleId, module.getTitle(), module.getOrderIndex());
        return module;
    }

    @Override
    @Transactional
    public Module toggleModule(Long moduleId) {
        Module module = getModule(moduleId);
        module.setIsActive(!Boolean.TRUE.equals(module.getIsActive()));
        moduleRepository.save(module);
        log.info("Модуль {} {}", moduleId, module.getIsActive() ? "включён" : "выключен");
        return module;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ModuleItem> getItems(Long moduleId) {
        return moduleItemRepository.findByModuleIdOrderByOrderIndexAscIdAsc(moduleId);
    }

    @Override
    @Transactional(readOnly = true)
    public ModuleItem getItem(Long itemId) {
        return moduleItemRepository.findById(itemId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Учебный элемент не найден")
        );
    }

    @Override
    @Transactional
    public ModuleItem toggleItem(Long itemId) {
        ModuleItem item = getItem(itemId);
        item.setIsActive(!Boolean.TRUE.equals(item.getIsActive()));
        moduleItemRepository.save(item);
        log.info("Учебный элемент {} {}", itemId, item.getIsActive() ? "включён" : "выключен");
        return item;
    }

    @Override
    @Transactional(readOnly = true)
    public int nextItemNumber(Long moduleId) {
        int last = 0;
        for (ModuleItem item : moduleItemRepository.findByModuleIdOrderByOrderIndexAscIdAsc(moduleId)) {
            if (item.getOrderIndex() > last) {
                last = item.getOrderIndex();
            }
        }
        return last + 1;
    }

    @Override
    @Transactional
    public ModuleItem createItem(Long moduleId, ModuleItemForm form) {
        Module module = getModule(moduleId);
        ModuleItem item = ModuleItem.builder()
                .module(module)
                .build();
        fillItem(item, form);
        ModuleItem savedItem = moduleItemRepository.save(item);
        saveOrUpdateRitual(savedItem, form);
        saveDiagnosticQuestions(savedItem, form);
        log.info("В модуль {} добавлен элемент {} «{}» ({})",
                moduleId, savedItem.getId(), savedItem.getTitle(), savedItem.getItemType());
        return savedItem;
    }

    @Override
    @Transactional(readOnly = true)
    public ModuleItemForm toItemForm(Long itemId) {
        ModuleItem item = getItem(itemId);
        ModuleItemForm form = new ModuleItemForm();

        Optional<NeuroRitual> ritualOpt = neuroRitualRepository.findByModuleItemId(itemId);
        if (ritualOpt.isPresent()) {
            NeuroRitual ritual = ritualOpt.get();
            form.setRitualTitle(ritual.getTitle());
            form.setRitualInstructions(ritual.getInstructions());
            form.setRitualFrequencyPerWeek(ritual.getTargetFrequencyPerWeek());
        } else {
            form.setRitualFrequencyPerWeek(7);
        }

        form.setModuleId(item.getModule().getId());
        form.setTitle(item.getTitle());
        form.setItemType(item.getItemType());
        form.setOrderIndex(item.getOrderIndex());
        form.setVideoUrl(item.getVideoUrl());
        form.setContent(item.getContent());
        form.setAttachmentUrl(item.getAttachmentUrl());
        form.setIsMandatory(item.getIsMandatory());
        form.setIsActive(item.getIsActive());
        if (item.getItemType() == ModuleItem.ItemType.DIAGNOSTIC) {
            form.setDiagnosticQuestions(diagnosticService.toForms(itemId));
        }
        return form;
    }

    @Override
    @Transactional
    public ModuleItem updateItem(Long itemId, ModuleItemForm form) {
        ModuleItem item = getItem(itemId);
        Module currentModule = item.getModule();
        Long requestedModuleId = form.getModuleId();

        boolean moved = requestedModuleId != null && !Objects.equals(requestedModuleId, currentModule.getId());
        Module targetModule = currentModule;
        Integer newOrderIndex = null;

        if (moved) {
            targetModule = getModule(requestedModuleId);
            if (!Objects.equals(targetModule.getCourse().getId(), currentModule.getCourse().getId())) {
                throw new IllegalArgumentException("Нельзя перенести урок в модуль другого курса");
            }
            newOrderIndex = nextItemNumber(targetModule.getId());
        }

        fillItem(item, form);

        if (moved) {
            item.setModule(targetModule);
            item.setOrderIndex(newOrderIndex);
        }

        moduleItemRepository.save(item);
        saveOrUpdateRitual(item, form);
        saveDiagnosticQuestions(item, form);
        log.info("Учебный элемент {} изменён: «{}» ({}), модуль {}, номер {}",
                itemId, item.getTitle(), item.getItemType(), item.getModule().getId(), item.getOrderIndex());
        return item;
    }

    @Override
    @Transactional
    public Module moveModule(Long moduleId, boolean up) {
        Module current = getModule(moduleId);
        List<Module> modules = moduleRepository.findByCourseIdOrderByOrderIndexAscIdAsc(current.getCourse().getId());
        int index = findIndexById(modules, moduleId, Module::getId);
        int neighborIndex = up ? index - 1 : index + 1;
        if (index < 0 || neighborIndex < 0 || neighborIndex >= modules.size()) {
            return current;
        }

        Module neighbor = modules.get(neighborIndex);
        Integer currentOrder = current.getOrderIndex();
        Integer neighborOrder = neighbor.getOrderIndex();

        if (!Objects.equals(currentOrder, neighborOrder)) {
            current.setOrderIndex(neighborOrder);
            neighbor.setOrderIndex(currentOrder);
            moduleRepository.save(current);
            moduleRepository.save(neighbor);
        } else {
            Collections.swap(modules, index, neighborIndex);
            for (int i = 0; i < modules.size(); i++) {
                modules.get(i).setOrderIndex(i + 1);
            }
            moduleRepository.saveAll(modules);
        }

        log.info("Модуль {} перемещён {}", moduleId, up ? "вверх" : "вниз");
        return current;
    }

    @Override
    @Transactional
    public ModuleItem moveItem(Long itemId, boolean up) {
        ModuleItem current = getItem(itemId);
        List<ModuleItem> items = moduleItemRepository.findByModuleIdOrderByOrderIndexAscIdAsc(current.getModule().getId());
        int index = findIndexById(items, itemId, ModuleItem::getId);
        int neighborIndex = up ? index - 1 : index + 1;
        if (index < 0 || neighborIndex < 0 || neighborIndex >= items.size()) {
            return current;
        }

        ModuleItem neighbor = items.get(neighborIndex);
        Integer currentOrder = current.getOrderIndex();
        Integer neighborOrder = neighbor.getOrderIndex();

        if (!Objects.equals(currentOrder, neighborOrder)) {
            current.setOrderIndex(neighborOrder);
            neighbor.setOrderIndex(currentOrder);
            moduleItemRepository.save(current);
            moduleItemRepository.save(neighbor);
        } else {
            Collections.swap(items, index, neighborIndex);
            for (int i = 0; i < items.size(); i++) {
                items.get(i).setOrderIndex(i + 1);
            }
            moduleItemRepository.saveAll(items);
        }

        log.info("Учебный элемент {} перемещён {}", itemId, up ? "вверх" : "вниз");
        return current;
    }

    private <T> int findIndexById(List<T> list, Long id, java.util.function.Function<T, Long> idExtractor) {
        for (int i = 0; i < list.size(); i++) {
            if (Objects.equals(idExtractor.apply(list.get(i)), id)) {
                return i;
            }
        }
        return -1;
    }

    private void fillItem(ModuleItem item, ModuleItemForm form) {
        item.setTitle(form.getTitle().trim());
        item.setItemType(form.getItemType());
        item.setOrderIndex(form.getOrderIndex());
        item.setVideoUrl(VideoUrls.normalize(form.getVideoUrl()));
        item.setContent(blankToNull(form.getContent()));
        item.setAttachmentUrl(blankToNull(form.getAttachmentUrl()));
        item.setIsMandatory(Boolean.TRUE.equals(form.getIsMandatory()));
        item.setIsActive(Boolean.TRUE.equals(form.getIsActive()));
    }

    private void fillModule(Module module, ModuleForm form) {
        module.setTitle(form.getTitle().trim());
        module.setGoal(blankToNull(form.getGoal()));
        module.setOrderIndex(form.getOrderIndex());
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private void saveDiagnosticQuestions(ModuleItem item, ModuleItemForm form) {
        if (item.getItemType() == ModuleItem.ItemType.DIAGNOSTIC) {
            diagnosticService.saveQuestions(item, form.getDiagnosticQuestions());
        }
    }

    private void saveOrUpdateRitual(ModuleItem item, ModuleItemForm form) {
        if (item.getItemType() != ModuleItem.ItemType.NEURO_RITUAL) {
            return;
        }

        Integer frequency = form.getRitualFrequencyPerWeek();
        if (frequency == null) {
            frequency = 7;
        }
        if (frequency < 1 || frequency > 7) {
            return;
        }

        String ritualTitle = blankToNull(form.getRitualTitle());
        if (ritualTitle == null) {
            ritualTitle = item.getTitle();
        }
        String instructions = blankToNull(form.getRitualInstructions());

        Optional<NeuroRitual> ritualOpt = neuroRitualRepository.findByModuleItemId(item.getId());
        NeuroRitual ritual;
        if (ritualOpt.isPresent()) {
            ritual = ritualOpt.get();
        } else {
            ritual = NeuroRitual.builder()
                    .moduleItem(item)
                    .build();
        }

        ritual.setTitle(ritualTitle);
        ritual.setInstructions(instructions);
        ritual.setTargetFrequencyPerWeek(frequency);
        neuroRitualRepository.save(ritual);
    }
}

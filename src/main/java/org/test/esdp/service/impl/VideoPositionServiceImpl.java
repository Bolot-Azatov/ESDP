package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.User;
import org.test.esdp.repository.VideoPositionRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.VideoPositionService;

@Service
@RequiredArgsConstructor
public class VideoPositionServiceImpl implements VideoPositionService {

    private final VideoPositionRepository videoPositionRepository;
    private final AccessService accessService;
    private final CourseService courseService;

    @Override
    @Transactional(readOnly = true)
    public int getPosition(User user, Long itemId) {
        return videoPositionRepository
                .findByUserIdAndModuleItemId(user.getId(), itemId)
                .map(position -> position.getPositionSeconds())
                .orElse(0);
    }

    @Override
    @Transactional
    public void savePosition(User user, Long courseId, Long itemId, int seconds) {
        accessService.checkAccess(user, courseId);

        if (seconds < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        CourseStructure structure = courseService.getStructure(courseId);
        ModuleItem item = courseService.getItem(itemId);

        if (structure.moduleOf(item) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        videoPositionRepository.upsertPosition(user.getId(), itemId, seconds);
    }
}
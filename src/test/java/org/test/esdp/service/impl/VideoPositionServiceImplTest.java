package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.ModuleView;
import org.test.esdp.exception.CourseAccessDeniedException;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.User;
import org.test.esdp.model.VideoPosition;
import org.test.esdp.repository.VideoPositionRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.CourseService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VideoPositionServiceImplTest {

    @Mock
    private VideoPositionRepository videoPositionRepository;
    @Mock
    private AccessService accessService;
    @Mock
    private CourseService courseService;

    @InjectMocks
    private VideoPositionServiceImpl videoPositionService;

    @Test
    void positionIsZeroWhenNothingSaved() {
        when(videoPositionRepository.findByUserIdAndModuleItemId(1L, 20L)).thenReturn(Optional.empty());

        assertEquals(0, videoPositionService.getPosition(user(1L), 20L));
    }

    @Test
    void savedPositionIsReturned() {
        VideoPosition position = VideoPosition.builder().positionSeconds(125).build();
        when(videoPositionRepository.findByUserIdAndModuleItemId(1L, 20L)).thenReturn(Optional.of(position));

        assertEquals(125, videoPositionService.getPosition(user(1L), 20L));
    }

    @Test
    void savePositionWithinCourse() {
        User user = user(1L);
        ModuleItem item = item(20L);
        when(courseService.getStructure(5L)).thenReturn(structure(item));
        when(courseService.getItem(20L)).thenReturn(item);

        videoPositionService.savePosition(user, 5L, 20L, 90);

        verify(videoPositionRepository).upsertPosition(1L, 20L, 90);
    }

    @Test
    void noAccessThrowsAndSavesNothing() {
        User user = user(1L);
        doThrow(new CourseAccessDeniedException(5L)).when(accessService).checkAccess(user, 5L);

        assertThrows(CourseAccessDeniedException.class,
                () -> videoPositionService.savePosition(user, 5L, 20L, 90));

        verify(videoPositionRepository, never()).upsertPosition(anyLong(), anyLong(), anyInt());
    }

    @Test
    void negativeSecondsReturns400() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> videoPositionService.savePosition(user(1L), 5L, 20L, -1));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(videoPositionRepository, never()).upsertPosition(anyLong(), anyLong(), anyInt());
    }

    @Test
    void itemFromAnotherCourseReturns404() {
        ModuleItem otherItem = item(99L);
        when(courseService.getStructure(5L)).thenReturn(structure(item(20L)));
        when(courseService.getItem(99L)).thenReturn(otherItem);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> videoPositionService.savePosition(user(1L), 5L, 99L, 30));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(videoPositionRepository, never()).upsertPosition(anyLong(), anyLong(), anyInt());
    }

    private User user(Long id) {
        User user = new User();
        user.setId(id);
        return user;
    }

    private ModuleItem item(Long id) {
        ModuleItem item = ModuleItem.builder().itemType(ModuleItem.ItemType.THEORY).build();
        item.setId(id);
        return item;
    }

    private CourseStructure structure(ModuleItem item) {
        return new CourseStructure(null, List.of(new ModuleView(null, List.of(item), 1)));
    }
}

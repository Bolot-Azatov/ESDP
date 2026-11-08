package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.StudentMaterialView;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.User;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.MaterialService;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class MaterialServiceImpl implements MaterialService {

    private final AccessService accessService;

    @Override
    @Transactional(readOnly = true)
    public List<StudentMaterialView> getMaterialsForUser(User user) {
        List<Course> courses = getSortedCourses(accessService.getActiveEnrollments(user));

        List<StudentMaterialView> materials = new ArrayList<>();
        Set<Long> addedItemIds = new HashSet<>();

        for (Course course : courses) {
            for (Module module : course.getModules()) {
                if (!Boolean.TRUE.equals(module.getIsActive())) {
                    continue;
                }

                for (ModuleItem item : module.getItems()) {
                    if (!isMaterial(item)) {
                        continue;
                    }
                    if (addedItemIds.contains(item.getId())) {
                        continue;
                    }

                    addedItemIds.add(item.getId());
                    materials.add(new StudentMaterialView(
                            item.getId(),
                            item.getTitle(),
                            course.getTitle(),
                            module.getTitle(),
                            item.getAttachmentUrl().trim(),
                            "/materials/" + item.getId()
                    ));
                }
            }
        }

        return materials;
    }

    private boolean isMaterial(ModuleItem item) {
        if (item.getItemType() != ModuleItem.ItemType.MATERIAL_PDF) {
            return false;
        }
        if (!Boolean.TRUE.equals(item.getIsActive())) {
            return false;
        }
        if (item.getAttachmentUrl() == null || item.getAttachmentUrl().isBlank()) {
            return false;
        }
        return true;
    }

    private List<Course> getSortedCourses(List<Enrollment> enrollments) {
        List<Course> courses = new ArrayList<>();
        Set<Long> addedCourseIds = new HashSet<>();

        for (Enrollment enrollment : enrollments) {
            Course course = enrollment.getCourse();
            if (addedCourseIds.contains(course.getId())) {
                continue;
            }
            addedCourseIds.add(course.getId());

            int position = 0;
            while (position < courses.size() && sortOrder(courses.get(position)) <= sortOrder(course)) {
                position++;
            }
            courses.add(position, course);
        }

        return courses;
    }

    private int sortOrder(Course course) {
        if (course.getSortOrder() == null) {
            return 0;
        }
        return course.getSortOrder();
    }
}
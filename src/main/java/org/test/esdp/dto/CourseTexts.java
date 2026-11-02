package org.test.esdp.dto;

import lombok.Getter;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;

import java.util.HashMap;
import java.util.Map;

@Getter
public class CourseTexts {

    private final ContentLanguage language;
    private final String courseTitle;
    private final Map<Long, ModuleText> modules = new HashMap<>();
    private final Map<Long, ItemText> items = new HashMap<>();

    public CourseTexts(ContentLanguage language, String courseTitle) {
        this.language = language;
        this.courseTitle = courseTitle;
    }

    public void putModule(Long moduleId, ModuleText text) {
        modules.put(moduleId, text);
    }

    public void putItem(Long itemId, ItemText text) {
        items.put(itemId, text);
    }

    public ModuleText module(Module module) {
        ModuleText text = modules.get(module.getId());
        return text != null ? text : new ModuleText(module.getTitle(), module.getGoal());
    }

    public ItemText item(ModuleItem item) {
        ItemText text = items.get(item.getId());
        return text != null
                ? text
                : new ItemText(item.getTitle(), item.getContent(), item.getVideoUrl(), item.getAttachmentUrl(),
                        language.isBase());
    }
}

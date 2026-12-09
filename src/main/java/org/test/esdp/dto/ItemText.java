package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.test.esdp.util.VideoUrls;

@Getter
@AllArgsConstructor
public class ItemText {

    private String title;
    private String content;
    private String videoUrl;
    private String attachmentUrl;
    private boolean translated;

    public String getVideoUrl() {
        return VideoUrls.normalize(videoUrl);
    }
}

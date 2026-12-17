package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SitePageView {

    private String title;
    private String html;
    private String subtitle;
    private String summary;
    private String imageUrl;

    public SitePageView(String title, String html) {
        this.title = title;
        this.html = html;
    }
}

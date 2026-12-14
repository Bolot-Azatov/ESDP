package org.test.esdp.service;

import org.test.esdp.dto.SitePageForm;
import org.test.esdp.dto.SitePageView;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.SitePage;

import java.util.List;

public interface SitePageService {

    List<SitePage> findAll();

    SitePageView getPage(String slug, ContentLanguage language);

    SitePageForm getForm(String slug, ContentLanguage language);

    void save(String slug, ContentLanguage language, SitePageForm form);
}

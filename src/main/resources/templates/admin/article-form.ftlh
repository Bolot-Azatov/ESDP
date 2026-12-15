<#import "/spring.ftl" as spring/>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/admin.ftlh" as a>

<#macro fieldErrors path>
    <@spring.bind path/>
    <#list spring.status.errorMessages as error>
        <div class="invalid-feedback d-block">${error}</div>
    </#list>
</#macro>

<#function isFieldInvalid path>
    <@spring.bind path/>
    <#return spring.status.error>
</#function>

<#if articleId??>
    <#assign pageTitle = c.t("admin.articles.editTitle")>
    <#assign formAction = "/admin/articles/" + articleId?c>
    <#assign crumbs = [
    {"label": c.t("admin.menu.articles"), "url": "/admin/articles"},
    {"label": (articleForm.title?has_content)?then(articleForm.title, pageTitle), "url": ""}
    ]>
<#else>
    <#assign pageTitle = c.t("admin.articles.newTitle")>
    <#assign formAction = "/admin/articles">
    <#assign crumbs = [
    {"label": c.t("admin.menu.articles"), "url": "/admin/articles"},
    {"label": pageTitle, "url": ""}
    ]>
</#if>

<@a.admin title=pageTitle
active="articles"
crumbs=crumbs
topActionUrl="/admin/articles"
topActionLabel=c.t("admin.menu.articles")
topActionIcon="bi-arrow-left"
css=["content.css"]
js=["unsaved-guard.js"]
hasRichEditor=true>

    <form enctype="multipart/form-data" method="post" action="${formAction}" data-dirty-form novalidate>
        <#if _csrf??>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        </#if>

        <@spring.bind "articleForm"/>
        <#if spring.status.errorMessages?has_content>
            <div class="be-alert be-alert--error mb-3">
                <i class="bi bi-exclamation-circle"></i>
                <div>
                    <#list spring.status.errorMessages as error>
                        <div>${error}</div>
                    </#list>
                </div>
            </div>
        </#if>

        <div class="row g-3">
            <div class="col-xxl-8">
                <section class="form-section">
                    <h2 class="form-section__title">${c.t("admin.courseForm.main")}</h2>

                    <div class="row g-3 mt-1">
                        <div class="col-md-8">
                            <label class="form-label req" for="title">${c.t("admin.articles.field.title")}</label>
                            <input type="text"
                                   class="form-control<#if isFieldInvalid("articleForm.title")> is-invalid</#if>"
                                   id="title"
                                   name="title"
                                   value="${(articleForm.title)!''}"
                                   maxlength="255">
                            <@fieldErrors "articleForm.title"/>
                            <div class="char-count" data-count-for="title"></div>
                        </div>

                        <div class="col-md-4">
                            <label class="form-label" for="rubric">${c.t("admin.articles.field.rubric")}</label>
                            <select class="form-select<#if isFieldInvalid("articleForm.rubric")> is-invalid</#if>"
                                    id="rubric"
                                    name="rubric">
                                <option value="">${c.t("admin.articles.rubricEmpty")}</option>
                                <#list rubrics as r>
                                    <option value="${r.name()}"
                                            <#if articleForm.rubric?? && articleForm.rubric == r>selected</#if>>
                                        ${c.t("blog.rubric." + r.name())}
                                    </option>
                                </#list>
                            </select>
                            <@fieldErrors "articleForm.rubric"/>
                        </div>

                        <div class="col-12">
                            <label class="form-label" for="summary">${c.t("admin.articles.field.summary")}</label>
                            <textarea class="form-control<#if isFieldInvalid("articleForm.summary")> is-invalid</#if>"
                                      id="summary"
                                      name="summary"
                                      rows="3"
                                      maxlength="500">${(articleForm.summary)!''}</textarea>
                            <@fieldErrors "articleForm.summary"/>
                            <div class="char-count" data-count-for="summary"></div>
                        </div>

                        <div class="col-12">
                            <label class="form-label req" for="content">${c.t("admin.articles.field.content")}</label>
                            <textarea class="form-control<#if isFieldInvalid("articleForm.content")> is-invalid</#if>"
                                      id="content"
                                      name="content"
                                      data-rich-editor="420"
                                      rows="14">${(articleForm.content)!''}</textarea>
                            <@fieldErrors "articleForm.content"/>
                        </div>
                    </div>
                </section>
            </div>

            <div class="col-xxl-4">
                <section class="form-section">
                    <h2 class="form-section__title">${c.t("admin.courseForm.publishSection")}</h2>
                    <div class="form-check form-switch mt-2">
                        <input class="form-check-input"
                               type="checkbox"
                               role="switch"
                               id="isPublished"
                               name="isPublished"
                               value="true"
                               <#if (articleForm.isPublished)!false>checked</#if>>
                        <label class="form-check-label fw-bold" for="isPublished">
                            ${c.t("admin.articles.published")}
                        </label>
                    </div>
                    <#if articleId?? && ((articleForm.isPublished)!false)>
                        <a href="/blog/${articleId?c}" target="_blank" rel="noopener" class="btn btn-sm btn-outline-primary mt-3">
                            <i class="bi bi-box-arrow-up-right me-1"></i> ${c.t("admin.courses.onSite")}
                        </a>
                    </#if>
                </section>

                <section class="form-section">
                    <h2 class="form-section__title">${c.t("admin.courseForm.coverSection")}</h2>
                    <p class="form-section__sub">${c.t("admin.courseForm.coverHint")}</p>

                    <div class="cover-preview mb-3" data-cover-preview>
                        <#if (articleForm.coverUrl)?has_content>
                            <img src="${articleForm.coverUrl}" alt="${(articleForm.title)!''}">
                        <#else>
                            <i class="bi bi-file-earmark-richtext"></i>
                        </#if>
                    </div>

                    <div>
                        <label class="form-label" for="coverUrl">${c.t("admin.courseForm.cover")}</label>
                        <input type="text"
                               class="form-control<#if isFieldInvalid("articleForm.coverUrl")> is-invalid</#if>"
                               id="coverUrl"
                               name="coverUrl"
                               maxlength="255"
                               value="${(articleForm.coverUrl)!''}"
                               placeholder="/images/covers/article1.jpg">
                        <@fieldErrors "articleForm.coverUrl"/>
                        <div class="char-count" data-count-for="coverUrl"></div>
                    </div>
                </section>
            </div>
        </div>

        <div class="save-bar">
            <span class="save-bar__note" data-dirty-note data-dirty-text="${c.t("admin.saveBar.dirty")}">
                <i class="bi bi-check2-circle"></i> ${c.t("admin.saveBar.clean")}
            </span>
            <a href="/admin/articles" class="btn btn-outline-primary">${c.t("admin.cancel")}</a>
            <button type="submit" class="btn btn-primary">
                <i class="bi bi-check-lg me-1"></i> ${c.t("admin.save")}
            </button>
        </div>
    </form>

</@a.admin>
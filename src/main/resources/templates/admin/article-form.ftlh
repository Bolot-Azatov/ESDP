<#import "../layout.ftlh" as l>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/admin-form.ftlh" as af>

<#if articleId??>
    <#assign pageTitle = c.t("admin.articles.editTitle")>
    <#assign formAction = "/admin/articles/" + articleId?c>
<#else>
    <#assign pageTitle = c.t("admin.articles.newTitle")>
    <#assign formAction = "/admin/articles">
</#if>

<@l.main title=pageTitle>
    <link rel="stylesheet" href="/css/admin-courses.css">
    <link rel="stylesheet" href="/css/content.css">

    <section class="section">
        <div class="wrap">
            <div class="courses-head">
                <div>
                    <span class="eyebrow">${c.t("admin.eyebrow")}</span>
                    <h1 class="h2">${pageTitle}</h1>
                </div>
                <a href="/admin/articles" class="admin-btn">${c.t("admin.articles.back")}</a>
            </div>

            <form method="post" action="${formAction}" class="card admin-form course-form">
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>

                <label class="field">
                    ${c.t("admin.articles.field.title")}
                    <input class="input" type="text" name="title" maxlength="255" value="${(articleForm.title)!''}">
                    <@af.errors "articleForm.title"/>
                </label>

                <label class="field">
                    ${c.t("admin.articles.field.rubric")}
                    <select class="input" name="rubric">
                        <option value="">${c.t("admin.articles.rubricEmpty")}</option>
                        <#list rubrics as r>
                            <option value="${r.name()}" <#if articleForm.rubric?? && articleForm.rubric == r>selected</#if>>
                                ${c.t("blog.rubric." + r.name())}
                            </option>
                        </#list>
                    </select>
                    <@af.errors "articleForm.rubric"/>
                </label>

                <label class="field">
                    ${c.t("admin.articles.field.summary")}
                    <textarea class="input" name="summary" rows="3" maxlength="500">${(articleForm.summary)!''}</textarea>
                    <@af.errors "articleForm.summary"/>
                </label>

                <label class="field">
                    ${c.t("admin.articles.field.content")}
                    <textarea class="input" name="content" data-rich-editor="420" rows="14">${(articleForm.content)!''}</textarea>
                    <@af.errors "articleForm.content"/>
                </label>

                <label class="field">
                    ${c.t("admin.courseForm.cover")}
                    <input class="input" type="text" name="coverUrl" maxlength="255" value="${(articleForm.coverUrl)!''}" placeholder="/images/covers/article1.jpg">
                    <@af.errors "articleForm.coverUrl"/>
                </label>

                <label class="course-form__check">
                    <input type="checkbox" name="isPublished" value="true" <#if (articleForm.isPublished)!false>checked</#if>>
                    ${c.t("admin.articles.published")}
                </label>

                <div class="course-form__buttons">
                    <button type="submit" class="admin-btn">${c.t("admin.save")}</button>
                    <a href="/admin/articles" class="admin-btn">${c.t("admin.cancel")}</a>
                </div>
            </form>
        </div>
    </section>
    <@af.formatToolbar/>
    <script src="/js/unsaved-guard.js" defer></script>
</@l.main>
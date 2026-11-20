<#import "/spring.ftl" as spring/>
<#import "../layout.ftlh" as l>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/admin-form.ftlh" as af>

<#macro fieldError path>
    <@spring.bind path/>
    <#if spring.status.errorMessages?has_content>
        <span class="field-error">${spring.status.errorMessages?first}</span>
    </#if>
</#macro>

<#if courseId??>
    <#assign pageTitle = c.t("admin.courseForm.editTitle")>
    <#assign formAction = "/admin/courses/" + courseId?c>
<#else>
    <#assign pageTitle = c.t("admin.courseForm.newTitle")>
    <#assign formAction = "/admin/courses">
</#if>

<@l.main title=pageTitle>
    <link rel="stylesheet" href="/css/admin-courses.css">
    <link rel="stylesheet" href="/css/admin-structure.css">
    <link rel="stylesheet" href="/css/content.css">
    <link rel="stylesheet" href="/css/format-toolbar.css">

    <section class="section">
        <div class="wrap">
            <div class="courses-head">
                <div>
                    <span class="eyebrow">${c.t("admin.eyebrow")}</span>
                    <h1 class="h2">${pageTitle}</h1>
                </div>
                <a href="/admin/courses" class="admin-btn">${c.t("admin.courseForm.back")}</a>
            </div>

            <#if courseId??>
                <@af.versionTabs current="ru" editUrl="/admin/courses/${courseId?c}/edit"
                translationsUrl="/admin/courses/${courseId?c}/translations/" statuses=courseTranslationStatuses kind="course"/>
                <@af.baseNote/>
            <#else>
                <@af.baseNote isNew=true/>
            </#if>

            <form enctype="multipart/form-data" method="post" action="${formAction}" class="card admin-form course-form">
                <@af.errors "courseForm"/>
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>

                <h2 class="course-form__title">${c.t("admin.courseForm.main")}</h2>

                <label class="field">
                    ${c.t("admin.courseForm.title")}
                    <input class="input" type="text" name="title" value="${(courseForm.title)!''}">
                    <@fieldError "courseForm.title"/>
                </label>

                <label class="field">
                    ${c.t("admin.courseForm.category")}
                    <select class="input" name="categoryId">
                        <option value="">${c.t("admin.courseForm.categoryPlaceholder")}</option>
                        <#list categories as category>
                            <option value="${category.id?c}"
                                    <#if courseForm.categoryId?? && courseForm.categoryId == category.id>selected</#if>>
                                ${category.title}
                            </option>
                        </#list>
                    </select>
                    <@fieldError "courseForm.categoryId"/>
                </label>

                <label class="field">
                    ${c.t("admin.description")}
                    <textarea class="input" name="description" data-format rows="6">${(courseForm.description)!''}</textarea>
                    <@fieldError "courseForm.description"/>
                </label>

                <label class="field">
                    ${c.t("admin.courseForm.cover")}
                    <input class="input" type="text" name="coverUrl" value="${(courseForm.coverUrl)!''}" placeholder="/images/covers/course1.jpg">
                    <@fieldError "courseForm.coverUrl"/>
                    <input class="input" type="file" name="coverFile" accept="image/jpeg,image/png,image/webp,.jpg,.jpeg,.png,.webp">
                    <span class="adm-hint">${c.t("admin.upload.keepExisting")}</span>
                </label>

                <div class="course-form__row">
                    <label class="field">
                        ${c.t("admin.courses.col.price")}
                        <input class="input" type="number" step="0.01" min="0" name="price"
                               value="<#if courseForm.price??>${courseForm.price?c}</#if>">
                        <@fieldError "courseForm.price"/>
                    </label>

                    <label class="field">
                        ${c.t("admin.courseForm.currency")}
                        <select class="input" name="currency">
                            <#list currencies as currency>
                                <option value="${currency}" <#if (courseForm.currency!'') == currency>selected</#if>>${currency}</option>
                            </#list>
                        </select>
                        <@fieldError "courseForm.currency"/>
                    </label>

                    <label class="field">
                        ${c.t("admin.courseForm.access")}
                        <input class="input" type="number" min="1" name="accessDurationDays"
                               value="<#if courseForm.accessDurationDays??>${courseForm.accessDurationDays?c}</#if>">
                        <@fieldError "courseForm.accessDurationDays"/>
                    </label>

                    <label class="field">
                        ${c.t("admin.courseForm.sortOrder")}
                        <input class="input" type="number" min="0" name="sortOrder"
                               value="<#if courseForm.sortOrder??>${courseForm.sortOrder?c}</#if>">
                        <@fieldError "courseForm.sortOrder"/>
                    </label>
                </div>

                <h2 class="course-form__title">${c.t("admin.courseForm.page")}</h2>
                <p class="course-form__hint">${c.t("admin.courseForm.pageHint")}</p>

                <label class="field">
                    ${c.t("admin.courseForm.audience")}
                    <textarea class="input" name="audience">${(courseForm.audience)!''}</textarea>
                    <@fieldError "courseForm.audience"/>
                </label>

                <label class="field">
                    ${c.t("admin.courseForm.problems")}
                    <textarea class="input" name="problems">${(courseForm.problems)!''}</textarea>
                    <@fieldError "courseForm.problems"/>
                </label>

                <label class="field">
                    ${c.t("admin.courseForm.results")}
                    <textarea class="input" name="results">${(courseForm.results)!''}</textarea>
                    <@fieldError "courseForm.results"/>
                </label>

                <div class="course-form__row">
                    <label class="field">
                        ${c.t("admin.courseForm.format")}
                        <input class="input" type="text" name="formatInfo" value="${(courseForm.formatInfo)!''}" placeholder="${c.t("admin.courseForm.formatPlaceholder")}">
                        <@fieldError "courseForm.formatInfo"/>
                    </label>

                    <label class="field">
                        ${c.t("admin.courseForm.duration")}
                        <input class="input" type="text" name="durationInfo" value="${(courseForm.durationInfo)!''}" placeholder="${c.t("admin.courseForm.durationPlaceholder")}">
                        <@fieldError "courseForm.durationInfo"/>
                    </label>
                </div>

                <label class="field">
                    ${c.t("admin.courseForm.materials")}
                    <textarea class="input" name="materialsInfo">${(courseForm.materialsInfo)!''}</textarea>
                    <@fieldError "courseForm.materialsInfo"/>
                </label>

                <label class="field">
                    ${c.t("admin.courseForm.curator")}
                    <textarea class="input" name="curatorInfo">${(courseForm.curatorInfo)!''}</textarea>
                    <@fieldError "courseForm.curatorInfo"/>
                </label>

                <label class="field">
                    ${c.t("admin.courseForm.certificate")}
                    <textarea class="input" name="certificateRules">${(courseForm.certificateRules)!''}</textarea>
                    <@fieldError "courseForm.certificateRules"/>
                </label>

                <label class="course-form__check">
                    <input type="checkbox" name="isPublished" value="true" <#if (courseForm.isPublished)!false>checked</#if>>
                    ${c.t("admin.courseForm.published")}
                </label>

                <div class="course-form__buttons">
                    <button type="submit" class="admin-btn">${c.t("admin.save")}</button>
                    <a href="/admin/courses" class="admin-btn">${c.t("admin.cancel")}</a>
                </div>
            </form>
        </div>
    </section>
    <@af.formatToolbar/>
</@l.main>

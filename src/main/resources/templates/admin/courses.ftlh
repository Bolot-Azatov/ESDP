<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/admin.ftlh" as a>
<#import "../macros/pagination.ftlh" as pg>

<@a.admin title=c.t("admin.courses.title")
active="courses"
topActionUrl="/admin/courses/new"
topActionLabel=c.t("admin.courses.newBtn")
topActionIcon="bi-plus-lg">

    <#if courseMessage??>
        <div class="be-alert be-alert--success mb-3">
            <i class="bi bi-check-circle"></i>
            <span>${courseMessage}</span>
        </div>
    </#if>

    <#if courses?has_content>
        <div class="be-table-wrap mb-3">
            <table class="be-table adm-table be-table--stack be-table--stack-xl">
                <thead>
                <tr>
                    <th>${c.t("admin.courses.col.order")}</th>
                    <th>${c.t("admin.title")}</th>
                    <th>${c.t("admin.courses.col.price")}</th>
                    <th>${c.t("admin.courses.col.access")}</th>
                    <th>${c.t("admin.status")}</th>
                    <th></th>
                </tr>
                </thead>
                <tbody>
                <#list courses as course>
                    <tr>
                        <td data-label="${c.t("admin.courses.col.order")}">
                            <span class="num-pill d-inline-grid" style="width:34px;height:34px">${course.sortOrder}</span>
                        </td>
                        <td data-label="${c.t("admin.title")}">
                            <div class="d-flex align-items-center gap-3">
                                <span class="cover-thumb<#if (course?index % 2) == 1> cover-thumb--alt</#if>">
                                    <#if course.coverUrl?has_content>
                                        <img src="${course.coverUrl}" alt="${course.title}">
                                    <#else>
                                        <i class="bi bi-laptop"></i>
                                    </#if>
                                </span>
                                <div class="min-w-0">
                                    <b class="d-block">${course.title}</b>
                                    <#if course.category??>
                                        <small class="text-secondary">${course.category.title}</small>
                                    </#if>
                                </div>
                            </div>
                        </td>
                        <td data-label="${c.t("admin.courses.col.price")}" class="text-nowrap">
                            ${course.price} ${course.currency}
                        </td>
                        <td data-label="${c.t("admin.courses.col.access")}" class="text-nowrap">
                            ${c.t("admin.courses.days", course.accessDurationDays?c)}
                        </td>
                        <td data-label="${c.t("admin.status")}">
                            <form method="post" action="/admin/courses/${course.id?c}/publish" class="state-switch form-check form-switch">
                                <#if _csrf??>
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                </#if>
                                <input class="form-check-input"
                                       type="checkbox"
                                       role="switch"
                                       id="publish-${course.id?c}"
                                       <#if course.isPublished>checked</#if>
                                       onchange="this.style.pointerEvents='none'; this.form.submit();"
                                       aria-label="${c.t("admin.status")}">
                                <label class="form-check-label" for="publish-${course.id?c}">
                                    <#if course.isPublished>${c.t("admin.courses.published")}<#else>${c.t("admin.courses.draft")}</#if>
                                </label>
                            </form>
                        </td>
                        <td data-label="" class="text-end">
                            <div class="row-actions">
                                <a href="/admin/courses/${course.id?c}/edit"
                                   class="icon-btn"
                                   data-bs-toggle="tooltip"
                                   data-bs-title="${c.t("admin.edit")}"
                                   aria-label="${c.t("admin.edit")}">
                                    <i class="bi bi-pencil"></i>
                                </a>
                                <a href="/admin/courses/${course.id?c}/modules" class="btn btn-sm btn-outline-primary">
                                    ${c.t("admin.courses.modules")}
                                </a>
                                <#if course.isPublished>
                                    <a href="/courses/${course.id?c}"
                                       target="_blank"
                                       rel="noopener"
                                       class="icon-btn"
                                       data-bs-toggle="tooltip"
                                       data-bs-title="${c.t("admin.courses.onSite")}"
                                       aria-label="${c.t("admin.courses.onSite")}">
                                        <i class="bi bi-box-arrow-up-right"></i>
                                    </a>
                                </#if>
                            </div>
                        </td>
                    </tr>
                </#list>
                </tbody>
            </table>
        </div>

        <@pg.pager page=page url="/admin/courses" extra=""/>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-journal-bookmark"></i></div>
            <h2 class="h4">${c.t("admin.courses.empty")}</h2>
            <a href="/admin/courses/new" class="btn btn-primary mt-2">
                <i class="bi bi-plus-lg me-1"></i> ${c.t("admin.courses.newBtn")}
            </a>
        </div>
    </#if>

</@a.admin>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/admin.ftlh" as a>
<#import "../macros/pagination.ftlh" as pg>

<@a.admin title=c.t("admin.corporate.title")
subtitle=c.t("admin.corporate.hint")
active="corporate">

    <#if corporateSuccess??>
        <div class="be-alert be-alert--success mb-3">
            <i class="bi bi-check-circle"></i>
            <span>${c.t(corporateSuccess, requestNumber!"")}</span>
        </div>
    </#if>
    <#if corporateError??>
        <div class="be-alert be-alert--error mb-3">
            <i class="bi bi-exclamation-circle"></i>
            <span>${c.t(corporateError, requestNumber!"")}</span>
        </div>
    </#if>

    <div class="filter-bar">
        <nav class="nav be-pills" aria-label="${c.t("admin.corporate.statusFilter")}">
            <a class="nav-link<#if !selectedStatus??> active</#if>" href="/admin/corporate-requests">
                ${c.t("admin.corporate.allStatuses")}
            </a>
            <#list statuses as s>
                <a class="nav-link<#if selectedStatus?? && selectedStatus == s> active</#if>"
                   href="/admin/corporate-requests?status=${s.name()}">
                    ${c.t("admin.corporate.status." + s.name())}
                </a>
            </#list>
        </nav>
    </div>

    <#if requests?has_content>
        <p class="text-secondary small fw-bold mb-2">${c.t("admin.corporate.total", page.totalElements?c)}</p>

        <div class="d-grid gap-3 mb-3">
            <#list requests as r>
                <article class="panel req-card" data-reveal>
                    <div class="req-card__head">
                        <span class="cover-thumb" style="width:44px;height:44px">
                            <i class="bi bi-building"></i>
                        </span>
                        <div class="min-w-0">
                            <b class="d-block">${r.companyName}</b>
                            <small class="text-secondary">${c.t("admin.corporate.requestNum", r.id?c)} · ${f.dateTime(r.createdAt)}</small>
                        </div>
                        <div class="ms-auto d-flex flex-wrap align-items-center gap-1">
                            <#if r.status == "NEW">
                                <span class="tag tag--blue">${c.t("admin.corporate.status.NEW")}</span>
                                <i class="bi bi-chevron-right text-secondary small"></i>
                                <span class="tag">${c.t("admin.corporate.status.IN_PROGRESS")}</span>
                                <i class="bi bi-chevron-right text-secondary small"></i>
                                <span class="tag">${c.t("admin.corporate.status.DONE")}</span>
                            <#elseif r.status == "IN_PROGRESS">
                                <span class="tag tag--success"><i class="bi bi-check2"></i> ${c.t("admin.corporate.status.NEW")}</span>
                                <i class="bi bi-chevron-right text-secondary small"></i>
                                <span class="tag tag--blue">${c.t("admin.corporate.status.IN_PROGRESS")}</span>
                                <i class="bi bi-chevron-right text-secondary small"></i>
                                <span class="tag">${c.t("admin.corporate.status.DONE")}</span>
                            <#else>
                                <span class="tag tag--success"><i class="bi bi-check2"></i> ${c.t("admin.corporate.status.NEW")}</span>
                                <i class="bi bi-chevron-right text-secondary small"></i>
                                <span class="tag tag--success"><i class="bi bi-check2"></i> ${c.t("admin.corporate.status.IN_PROGRESS")}</span>
                                <i class="bi bi-chevron-right text-secondary small"></i>
                                <span class="tag tag--blue"><i class="bi bi-check2"></i> ${c.t("admin.corporate.status.DONE")}</span>
                            </#if>
                        </div>
                    </div>

                    <div class="req-card__meta">
                        <span><i class="bi bi-person me-1"></i>${r.contactName}</span>
                        <a href="mailto:${r.email}"><i class="bi bi-envelope me-1"></i>${r.email}</a>
                        <#if r.phone?has_content>
                            <a href="tel:${r.phone}"><i class="bi bi-telephone me-1"></i>${r.phone}</a>
                        </#if>
                        <#if r.employeesCount??>
                            <span><i class="bi bi-people me-1"></i>${c.t("admin.corporate.employeesCount", r.employeesCount?c)}</span>
                        </#if>
                        <span>
                            <i class="bi bi-journal-bookmark me-1"></i>
                            <#if r.course??>${r.course.title}<#else>${c.t("admin.corporate.noCourse")}</#if>
                        </span>
                    </div>

                    <#if r.message?has_content>
                        <div class="req-card__body panel panel--soft py-2 px-3">${r.message}</div>
                    </#if>

                    <#if r.status != "DONE">
                        <#assign nextStatus = (r.status == "NEW")?then("IN_PROGRESS", "DONE")>
                        <#assign nextLabel = (r.status == "NEW")?then(c.t("admin.corporate.takeInProgress"), c.t("admin.corporate.markDone"))>
                        <div class="d-flex justify-content-end">
                            <form method="post" action="/admin/corporate-requests/${r.id?c}/status">
                                <#if _csrf??>
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                </#if>
                                <#if selectedStatus??>
                                    <input type="hidden" name="status" value="${selectedStatus.name()}"/>
                                </#if>
                                <input type="hidden" name="page" value="${page.number?c}"/>
                                <input type="hidden" name="newStatus" value="${nextStatus}"/>
                                <button type="submit" class="btn btn-sm btn-primary">
                                    ${nextLabel} <i class="bi bi-arrow-right ms-1"></i>
                                </button>
                            </form>
                        </div>
                    </#if>
                </article>
            </#list>
        </div>

        <#assign extra = "">
        <#if selectedStatus??>
            <#assign extra = "status=" + selectedStatus.name() + "&">
        </#if>
        <@pg.pager page=page url="/admin/corporate-requests" extra=extra/>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-building"></i></div>
            <h2 class="h4">${c.t("admin.corporate.empty")}</h2>
            <#if selectedStatus??>
                <a href="/admin/corporate-requests" class="btn btn-outline-primary mt-2">${c.t("admin.reset")}</a>
            </#if>
        </div>
    </#if>

</@a.admin>
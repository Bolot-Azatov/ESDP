<#import "/spring.ftl" as spring/>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/admin.ftlh" as a>
<#import "../macros/pagination.ftlh" as pg>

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

<@a.admin title=c.t("admin.enrollments.pageTitle")
pageTitle=c.t("admin.enrollments.title")
active="enrollments">

    <#if grantSuccess??>
        <div class="be-alert be-alert--success mb-3">
            <i class="bi bi-check-circle"></i>
            <span>${grantSuccess}</span>
        </div>
    </#if>
    <#if enrollmentSuccess??>
        <div class="be-alert be-alert--success mb-3">
            <i class="bi bi-check-circle"></i>
            <span>${enrollmentSuccess}</span>
        </div>
    </#if>
    <#if enrollmentError??>
        <div class="be-alert be-alert--error mb-3">
            <i class="bi bi-exclamation-circle"></i>
            <span>${enrollmentError}</span>
        </div>
    </#if>

    <section class="form-section mb-3">
        <h2 class="form-section__title">${c.t("admin.enrollments.grant")}</h2>
        <p class="form-section__sub">${c.t("admin.enrollments.grantSub")}</p>

        <form class="row g-3 align-items-start" method="post" action="/admin/enrollments" novalidate>
            <#if _csrf??>
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            </#if>

            <div class="col-md-6 col-xxl-3">
                <label class="form-label req" for="grantEmail">${c.t("admin.enrollments.studentEmail")}</label>
                <input class="form-control<#if isFieldInvalid("grantAccessForm.email")> is-invalid</#if>"
                       type="email"
                       id="grantEmail"
                       name="email"
                       value="${grantAccessForm.email!''}"
                       placeholder="student@example.com"
                       required>
                <@fieldErrors "grantAccessForm.email"/>
            </div>

            <div class="col-md-6 col-xxl-3">
                <label class="form-label req" for="grantCourse">${c.t("admin.course")}</label>
                <select class="form-select<#if isFieldInvalid("grantAccessForm.courseId")> is-invalid</#if>"
                        id="grantCourse"
                        name="courseId"
                        data-days-source
                        required>
                    <#list courses as course>
                        <option value="${course.id?c}"
                                data-days="${course.accessDurationDays?c}"
                                <#if grantAccessForm.courseId?? && grantAccessForm.courseId == course.id>selected</#if>>
                            ${course.title}
                        </option>
                    </#list>
                </select>
                <@fieldErrors "grantAccessForm.courseId"/>
            </div>

            <div class="col-md-4 col-xxl-2">
                <label class="form-label req" for="days">${c.t("admin.enrollments.days")}</label>
                <input class="form-control<#if isFieldInvalid("grantAccessForm.days")> is-invalid</#if>"
                       type="number"
                       id="days"
                       name="days"
                       min="1"
                       value="<#if grantAccessForm.days??>${grantAccessForm.days?c}</#if>"
                       required>
                <@fieldErrors "grantAccessForm.days"/>
            </div>

            <div class="col-md-4 col-xxl-2">
                <label class="form-label req" for="grantSource">${c.t("admin.enrollments.source")}</label>
                <select class="form-select<#if isFieldInvalid("grantAccessForm.sourceType")> is-invalid</#if>"
                        id="grantSource"
                        name="sourceType">
                    <option value="MANUAL" <#if grantAccessForm.sourceType?? && grantAccessForm.sourceType == "MANUAL">selected</#if>>
                        ${f.label("MANUAL")}
                    </option>
                    <option value="CORPORATE" <#if grantAccessForm.sourceType?? && grantAccessForm.sourceType == "CORPORATE">selected</#if>>
                        ${f.label("CORPORATE")}
                    </option>
                    <option value="GIFT" <#if grantAccessForm.sourceType?? && grantAccessForm.sourceType == "GIFT">selected</#if>>
                        ${f.label("GIFT")}
                    </option>
                </select>
                <@fieldErrors "grantAccessForm.sourceType"/>
            </div>

            <div class="col-md-4 col-xxl-2">
                <label class="form-label" for="grantCompany">${c.t("admin.enrollments.company")}</label>
                <input type="text"
                       class="form-control<#if isFieldInvalid("grantAccessForm.companyName")> is-invalid</#if>"
                       id="grantCompany"
                       name="companyName"
                       maxlength="150"
                       list="companyOptions"
                       autocomplete="off"
                       value="${grantAccessForm.companyName!""}">
                <datalist id="companyOptions">
                    <#list companies as company>
                        <option value="${company.name}">
                    </#list>
                </datalist>
                <div class="form-text">${c.t("admin.enrollments.companyHint")}</div>
                <@fieldErrors "grantAccessForm.companyName"/>
            </div>

            <div class="col-md-4 col-xxl-2">
                <label class="form-label d-none d-md-block">&nbsp;</label>
                <button type="submit" class="btn btn-primary w-100" <#if !courses?has_content>disabled</#if>>
                    <i class="bi bi-key me-1"></i> ${c.t("admin.enrollments.grant")}
                </button>
            </div>
        </form>
    </section>

    <form method="get" action="/admin/enrollments" class="filter-bar">
        <select id="courseId" name="courseId" class="form-select" style="flex-basis:320px" aria-label="${c.t("admin.enrollments.filter")}">
            <option value="">${c.t("admin.enrollments.allCourses")}</option>
            <#list courses as course>
                <option value="${course.id?c}" <#if selectedCourseId?? && selectedCourseId == course.id>selected</#if>>
                    ${course.title}
                </option>
            </#list>
        </select>

        <button type="submit" class="btn btn-primary">${c.t("admin.show")}</button>
        <button type="submit" class="btn btn-primary">${c.t("admin.show")}</button>
        <a href="/admin/enrollments" class="btn btn-outline-primary">${c.t("admin.reset")}</a>
    </form>

    <#if page.content?has_content>
        <div class="be-table-wrap mb-3">
            <table class="be-table adm-table be-table--stack be-table--stack-xl be-table--stack-xxl">
                <thead>
                <tr>
                    <th>ID</th>
                    <th>${c.t("admin.student")}</th>
                    <th>${c.t("admin.course")}</th>
                    <th>${c.t("admin.enrollments.col.source")}</th>
                    <th>${c.t("admin.enrollments.col.start")} — ${c.t("admin.enrollments.col.end")}</th>
                    <th>${c.t("admin.status")}</th>
                    <th>${c.t("admin.enrollments.col.curator")}</th>
                </tr>
                </thead>
                <tbody>
                <#list page.content as e>
                    <tr>
                        <td data-label="ID" class="text-secondary">#${e.id?c}</td>
                        <td data-label="${c.t("admin.student")}">
                            <b>${e.studentName}</b>
                            <small class="d-block text-secondary">${e.email}</small>
                        </td>
                        <td data-label="${c.t("admin.course")}">${e.courseTitle}</td>
                        <td data-label="${c.t("admin.enrollments.col.source")}">
                            <span class="tag">${f.label(e.sourceType)}</span>
                        </td>
                        <td data-label="${c.t("admin.enrollments.col.start")} — ${c.t("admin.enrollments.col.end")}" class="text-nowrap small">
                            ${f.dateTime(e.accessStartDate)}<br>— ${f.dateTime(e.accessEndDate)}
                        </td>
                        <td data-label="${c.t("admin.status")}">
                            <#if e.status == "ACTIVE">
                                <span class="tag tag--success">${f.label(e.status)}</span>
                            <#elseif e.status == "BLOCKED">
                                <span class="tag tag--danger">${f.label(e.status)}</span>
                            <#elseif e.status == "EXPIRED">
                                <span class="tag">${f.label(e.status)}</span>
                            <#else>
                                <span class="tag">${e.status}</span>
                            </#if>

                            <#if e.status == "ACTIVE" || e.status == "BLOCKED">
                                <form method="post" action="/admin/enrollments/${e.id?c}/toggle" class="mt-1">
                                    <#if _csrf??>
                                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                    </#if>
                                    <button type="submit" class="link-btn small <#if e.status == "BLOCKED">text-primary<#else>text-danger</#if>">
                                        <#if e.status == "BLOCKED">${c.t("admin.enrollments.restore")}<#else>${c.t("admin.block")}</#if>
                                    </button>
                                </form>
                            </#if>
                        </td>
                        <td data-label="${c.t("admin.enrollments.col.curator")}">
                            <form method="post" action="/admin/enrollments/${e.id?c}/curator" class="d-flex gap-1 assign-form">
                                <#if _csrf??>
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                </#if>
                                <select name="curatorId"
                                        class="form-select form-select-sm<#if !e.curatorId??> is-invalid</#if>"
                                        aria-label="${c.t("admin.enrollments.col.curator")}">
                                    <option value="">${c.t("admin.enrollments.noCurator")}</option>
                                    <#list curators as curator>
                                        <option value="${curator.id?c}"
                                                <#if e.curatorId?? && e.curatorId == curator.id>selected</#if>>
                                            ${curator.firstName} ${curator.lastName}
                                        </option>
                                    </#list>
                                </select>
                                <button type="submit" class="btn btn-sm btn-outline-primary">OK</button>
                            </form>
                        </td>
                    </tr>
                </#list>
                </tbody>
            </table>
        </div>

        <#assign extra = "">
        <#if selectedCourseId??>
            <#assign extra = "courseId=" + selectedCourseId?c + "&">
        </#if>
        <@pg.pager page=page url="/admin/enrollments" extra=extra/>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-key"></i></div>
            <h2 class="h4">${c.t("admin.enrollments.empty")}</h2>
        </div>
    </#if>

</@a.admin>
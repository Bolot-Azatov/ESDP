<#import "../layout.ftlh" as l>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/pagination.ftlh" as pg>

<@l.main title=c.t("admin.corporate.title")>
    <section class="section">
        <div class="wrap">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; flex-wrap: wrap; gap: 12px;">
                <div>
                    <span class="eyebrow">${c.t("admin.eyebrow")}</span>
                    <h1 class="h2" style="margin-bottom: 0;">${c.t("admin.corporate.title")}</h1>
                </div>
                <span class="muted">${c.t("admin.corporate.hint")}</span>
            </div>

            <#if corporateSuccess??>
                <div class="alert alert--success" style="margin-bottom: 16px;">${c.t(corporateSuccess, requestNumber!"")}</div>
            </#if>
            <#if corporateError??>
                <div class="alert alert--error" style="margin-bottom: 16px;">${c.t(corporateError, requestNumber!"")}</div>
            </#if>

            <form method="get" action="/admin/corporate-requests" class="card" style="padding: 16px 20px; margin-bottom: 24px;">
                <div style="display: flex; flex-wrap: wrap; gap: 16px; align-items: flex-end;">
                    <div style="flex: 1 1 220px;">
                        <label for="status" style="font-size: 13px; margin-bottom: 4px;">${c.t("admin.corporate.statusFilter")}</label>
                        <select id="status" name="status" class="input" style="margin: 0; min-height: 40px; padding: 6px 12px;">
                            <option value="">${c.t("admin.corporate.allStatuses")}</option>
                            <#list statuses as s>
                                <option value="${s.name()}" <#if selectedStatus?? && selectedStatus == s>selected</#if>>
                                    ${c.t("admin.corporate.status." + s.name())}
                                </option>
                            </#list>
                        </select>
                    </div>
                    <div style="display: flex; gap: 8px;">
                        <button type="submit" class="btn btn--primary" style="padding: 8px 18px; font-size: 14px;">${c.t("admin.show")}</button>
                        <#if selectedStatus??>
                            <a href="/admin/corporate-requests" class="btn btn-secondary" style="padding: 8px 14px; font-size: 14px;">${c.t("admin.reset")}</a>
                        </#if>
                    </div>
                </div>
            </form>

            <#if requests?has_content>
                <div class="card" style="overflow-x: auto;">
                    <table style="width: 100%; border-collapse: collapse; text-align: left; font-size: 14px;">
                        <thead>
                        <tr style="border-bottom: 2px solid var(--line);">
                            <th style="padding: 12px 10px;">${c.t("admin.date")}</th>
                            <th style="padding: 12px 10px;">${c.t("admin.corporate.col.company")}</th>
                            <th style="padding: 12px 10px;">${c.t("admin.corporate.col.contact")}</th>
                            <th style="padding: 12px 10px;">Email</th>
                            <th style="padding: 12px 10px;">${c.t("admin.corporate.col.phone")}</th>
                            <th style="padding: 12px 10px;">${c.t("admin.corporate.col.employees")}</th>
                            <th style="padding: 12px 10px;">${c.t("admin.course")}</th>
                            <th style="padding: 12px 10px;">${c.t("admin.status")}</th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list requests as r>
                            <tr style="border-bottom: 1px solid var(--line); vertical-align: top;">
                                <td style="padding: 12px 10px; color: var(--color-muted); white-space: nowrap;">
                                    ${f.dateTime(r.createdAt)}
                                </td>
                                <td style="padding: 12px 10px; font-weight: 600;">
                                    ${r.companyName}
                                    <#if r.message?has_content>
                                        <div style="font-weight: 400; color: var(--color-muted); white-space: pre-line; margin-top: 4px;">${r.message}</div>
                                    </#if>
                                </td>
                                <td style="padding: 12px 10px;">${r.contactName}</td>
                                <td style="padding: 12px 10px;">
                                    <a href="mailto:${r.email}" style="color: var(--moss);">${r.email}</a>
                                </td>
                                <td style="padding: 12px 10px; white-space: nowrap;">
                                    <#if r.phone?has_content>
                                        <a href="tel:${r.phone}" style="color: var(--moss);">${r.phone}</a>
                                    <#else>
                                        —
                                    </#if>
                                </td>
                                <td style="padding: 12px 10px;">
                                    <#if r.employeesCount??>${r.employeesCount?c}<#else>—</#if>
                                </td>
                                <td style="padding: 12px 10px;">
                                    <#if r.course??>${r.course.title}<#else>—</#if>
                                </td>
                                <td style="padding: 12px 10px; white-space: nowrap;">
                                    <div style="font-weight: 600; margin-bottom: 8px;">
                                        ${c.t("admin.corporate.status." + r.status.name())}
                                    </div>
                                    <#if r.status != "DONE">
                                        <form method="post" action="/admin/corporate-requests/${r.id?c}/status"
                                              style="display: flex; gap: 6px; align-items: center;">
                                            <#if _csrf??>
                                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                            </#if>
                                            <#if selectedStatus??>
                                                <input type="hidden" name="status" value="${selectedStatus.name()}"/>
                                            </#if>
                                            <input type="hidden" name="page" value="${page.number?c}"/>
                                            <select name="newStatus" class="input" style="margin: 0; min-height: 34px; padding: 4px 8px; font-size: 13px;">
                                                <#list statuses as s>
                                                    <option value="${s.name()}" <#if r.status == s>selected</#if>>
                                                        ${c.t("admin.corporate.status." + s.name())}
                                                    </option>
                                                </#list>
                                            </select>
                                            <button type="submit" class="btn btn-secondary" style="padding: 4px 12px; font-size: 13px;">${c.t("admin.save")}</button>
                                        </form>
                                    </#if>
                                </td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                </div>

                <#assign extra = "">
                <#if selectedStatus??>
                    <#assign extra = "status=" + selectedStatus.name() + "&">
                </#if>
                <p style="margin: 16px 0 0; font-size: 14px; color: var(--color-muted);">${c.t("admin.corporate.total", page.totalElements?c)}</p>
                <@pg.pager page=page url="/admin/corporate-requests" extra=extra/>
            <#else>
                <div class="card" style="text-align: center; padding: 48px 20px;">
                    <p style="font-size: 18px; color: var(--color-muted);">${c.t("admin.corporate.empty")}</p>
                </div>
            </#if>
        </div>
    </section>
</@l.main>
<#import "../layout.ftlh" as l>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/pagination.ftlh" as pg>

<@l.main title=c.t("admin.menu.feedback")>
    <section class="section">
        <div class="wrap">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; flex-wrap: wrap; gap: 12px;">
                <div>
                    <span class="eyebrow">${c.t("admin.eyebrow")}</span>
                    <h1 class="h2" style="margin-bottom: 0;">${c.t("admin.feedback.title")}</h1>
                </div>
                <span class="muted">${c.t("admin.feedback.hint")}</span>
            </div>

            <#if messages?has_content>
                <div class="card" style="overflow-x: auto;">
                    <table style="width: 100%; border-collapse: collapse; text-align: left; font-size: 14px;">
                        <thead>
                        <tr style="border-bottom: 2px solid var(--line);">
                            <th style="padding: 12px 10px;">${c.t("admin.date")}</th>
                            <th style="padding: 12px 10px;">${c.t("admin.feedback.col.name")}</th>
                            <th style="padding: 12px 10px;">Email</th>
                            <th style="padding: 12px 10px; min-width: 280px;">${c.t("admin.feedback.col.message")}</th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list messages as m>
                            <tr style="border-bottom: 1px solid var(--line); vertical-align: top;">
                                <td style="padding: 12px 10px; color: var(--color-muted); white-space: nowrap;">
                                    ${f.dateTime(m.createdAt)}
                                </td>
                                <td style="padding: 12px 10px; font-weight: 600;">${m.name}</td>
                                <td style="padding: 12px 10px;">
                                    <a href="mailto:${m.email}" style="color: var(--moss);">${m.email}</a>
                                </td>
                                <td style="padding: 12px 10px; white-space: pre-line;">${m.message}</td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                </div>

                <p style="margin: 16px 0 0; font-size: 14px; color: var(--color-muted);">${c.t("admin.feedback.total", page.totalElements?c)}</p>
                <@pg.pager page=page url="/admin/feedback"/>
            <#else>
                <div class="card" style="text-align: center; padding: 48px 20px;">
                    <p style="font-size: 18px; color: var(--color-muted);">${c.t("admin.feedback.empty")}</p>
                </div>
            </#if>
        </div>
    </section>
</@l.main>

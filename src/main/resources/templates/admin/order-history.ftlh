<#import "../layout.ftlh" as l>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>

<@l.main title=c.t("admin.order.title", order.id?c)>
    <section class="section">
        <div class="wrap">

            <p style="font-size: 14px; color: var(--color-muted); margin-bottom: 12px;">
                <a href="/admin/orders" style="color: var(--color-muted);">${c.t("admin.menu.orders")}</a> / ${c.t("admin.order.title", order.id?c)}
            </p>

            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; flex-wrap: wrap; gap: 12px;">
                <h2 class="h2" style="margin-bottom: 0;">${c.t("admin.order.title", order.id?c)}</h2>
                <span class="muted">${c.t("admin.order.subtitle")}</span>
            </div>

            <div class="card" style="margin-bottom: 24px; display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 16px;">
                <div>
                    <div style="font-size: 13px; color: var(--color-muted);">${c.t("admin.student")}</div>
                    <div style="font-weight: 600;">${order.user.firstName} ${order.user.lastName}</div>
                    <div style="font-size: 14px;">${order.user.email}</div>
                </div>
                <div>
                    <div style="font-size: 13px; color: var(--color-muted);">${c.t("admin.course")}</div>
                    <div style="font-weight: 600;">${order.course.title}</div>
                </div>
                <div>
                    <div style="font-size: 13px; color: var(--color-muted);">${c.t("admin.amount")}</div>
                    <div style="font-weight: 600;">${order.amount} ${order.currency}</div>
                </div>
                <div>
                    <div style="font-size: 13px; color: var(--color-muted);">${c.t("admin.status")}</div>
                    <div style="font-weight: 600;">${f.label(order.status)}</div>
                    <div style="font-size: 14px; color: var(--color-muted);">${c.t("admin.order.created", f.dateTime(order.createdAt))}</div>
                </div>
            </div>

            <#if events?has_content>
                <div class="card admin-table-wrap">
                    <table class="admin-table">
                        <thead>
                        <tr>
                            <th>${c.t("admin.date")}</th>
                            <th>${c.t("admin.orders.col.action")}</th>
                            <th>${c.t("admin.status")}</th>
                            <th>${c.t("admin.order.col.who")}</th>
                            <th>${c.t("admin.order.col.comment")}</th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list events as event>
                            <tr>
                                <td style="color: var(--color-muted); white-space: nowrap;">${f.dateTime(event.createdAt)}</td>
                                <td style="font-weight: 600;">${f.label(event.action)}</td>
                                <td style="white-space: nowrap;">
                                    <#if event.oldStatus?? || event.newStatus??>
                                        <#if event.oldStatus??>${f.label(event.oldStatus)}<#else>—</#if>
                                        →
                                        <#if event.newStatus??>${f.label(event.newStatus)}<#else>—</#if>
                                    <#else>
                                        —
                                    </#if>
                                </td>
                                <td>
                                    <#if event.actor??>
                                        ${event.actor.firstName} ${event.actor.lastName}
                                        <div style="font-size: 13px; color: var(--color-muted);">${event.actor.email}</div>
                                    <#else>
                                        <span style="color: var(--color-muted);">${c.t("admin.order.system")}</span>
                                    </#if>
                                </td>
                                <td>${event.comment!'—'}</td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                </div>
            <#else>
                <div class="card" style="text-align: center; padding: 40px 20px;">
                    <p style="color: var(--color-muted);">
                        ${c.t("admin.order.empty")}
                    </p>
                </div>
            </#if>

        </div>
    </section>
</@l.main>

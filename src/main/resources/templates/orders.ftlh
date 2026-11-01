<#import "macros/cabinet.ftlh" as c>
<#import "macros/format.ftlh" as f>
<#import "macros/pagination.ftlh" as pg>

<@c.cabinet title=c.t("cabinet.menu.orders") active="orders">

    <#if orderCreated??>
        <div class="alert alert--success">
            ${c.t("cabinet.orders.created")}
        </div>
    </#if>

    <#if orders?has_content>
        <div class="card">
            <table style="width: 100%; border-collapse: collapse; text-align: left;">
                <thead>
                <tr style="border-bottom: 2px solid var(--line);">
                    <th style="padding: 12px 8px;">${c.t("cabinet.orders.course")}</th>
                    <th style="padding: 12px 8px;">${c.t("cabinet.orders.amount")}</th>
                    <th style="padding: 12px 8px;">${c.t("cabinet.orders.status")}</th>
                    <th style="padding: 12px 8px;">${c.t("cabinet.orders.date")}</th>
                    <th style="padding: 12px 8px;">${c.t("cabinet.orders.access")}</th>
                </tr>
                </thead>
                <tbody>
                <#list orders as order>
                    <tr style="border-bottom: 1px solid var(--line);">
                        <td style="padding: 14px 8px; font-weight: 600;">
                            ${order.course.title}
                        </td>
                        <td style="padding: 14px 8px;">
                            ${order.amount} ${order.currency}
                        </td>
                        <td style="padding: 14px 8px;">
                            <#if order.status == "PENDING">
                                <span style="color: var(--amber); font-weight: 600;">${c.t("cabinet.order.status.PENDING")}</span>
                            <#elseif order.status == "PAID">
                                <span style="color: var(--moss); font-weight: 600;">${c.t("cabinet.order.status.PAID")}</span>
                            <#elseif order.status == "CANCELLED">
                                <span style="color: var(--color-muted);">${c.t("cabinet.order.status.CANCELLED")}</span>
                            <#elseif order.status == "REFUNDED">
                                <span style="color: #C62828;">${c.t("cabinet.order.status.REFUNDED")}</span>
                            <#else>
                                ${order.status}
                            </#if>
                        </td>
                        <td style="padding: 14px 8px; color: var(--color-muted);">
                            ${f.dateTime(order.createdAt)}
                        </td>
                        <td style="padding: 14px 8px;">
                            <#if order.status == "PAID" && accessEndDates[order.course.id?c]??>
                                ${f.date(accessEndDates[order.course.id?c])}
                            <#else>
                                —
                            </#if>
                        </td>
                    </tr>
                </#list>
                </tbody>
            </table>
        </div>
        <@pg.pager page=page url="/cabinet/orders"/>
    <#else>
        <div class="card" style="text-align: center; padding: 48px 20px;">
            <p style="font-size: 18px; margin-bottom: 20px; color: var(--color-muted);">
                ${c.t("cabinet.orders.empty")}
            </p>
            <a href="/courses" class="btn btn--primary">${c.t("cabinet.courses.browse")}</a>
        </div>
    </#if>

</@c.cabinet>
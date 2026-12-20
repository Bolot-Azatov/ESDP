<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/admin.ftlh" as a>
<#import "../macros/pagination.ftlh" as pg>

<#assign refundTag = {"NEW":"tag--warning","APPROVED":"tag--success","REJECTED":"tag--danger"}>
<#assign extra = selectedStatus???then("status=" + selectedStatus.name() + "&", "")>

<@a.admin title=c.t("admin.refunds.pageTitle") active="refunds">

    <div class="filter-bar">
        <nav class="nav be-pills" aria-label="${c.t("admin.refunds.filter")}">
            <a class="nav-link<#if !selectedStatus??> active</#if>" href="/admin/refund-requests">${c.t("admin.refunds.filter.all")}</a>
            <#list statuses as s>
                <a class="nav-link<#if selectedStatus?? && selectedStatus == s> active</#if>"
                   href="/admin/refund-requests?status=${s.name()}">${c.t("admin.refunds.filter." + s.name())}</a>
            </#list>
        </nav>
    </div>

    <#if requests?has_content>
        <p class="text-secondary small fw-bold mb-2">${c.t("admin.refunds.total", page.totalElements?c)}</p>

        <div class="be-table-wrap mb-3">
            <table class="be-table adm-table be-table--stack be-table--stack-xl">
                <thead>
                <tr>
                    <th>№</th>
                    <th>${c.t("admin.refunds.col.date")}</th>
                    <th>${c.t("admin.student")}</th>
                    <th>${c.t("admin.refunds.col.order")}</th>
                    <th>${c.t("admin.refunds.col.reason")}</th>
                    <th>${c.t("admin.status")}</th>
                    <th></th>
                </tr>
                </thead>
                <tbody>
                <#list requests as r>
                    <tr>
                        <td data-label="№" class="text-secondary">#${r.id?c}</td>
                        <td data-label="${c.t("admin.refunds.col.date")}" class="text-nowrap">${f.dateTime(r.createdAt)}</td>
                        <td data-label="${c.t("admin.student")}">
                            <div>
                                <b>${r.user.firstName} ${r.user.lastName}</b>
                                <small class="d-block text-secondary">${r.user.email}</small>
                            </div>
                        </td>
                        <td data-label="${c.t("admin.refunds.col.order")}">
                            <div>
                                <b>#${r.order.id?c}</b> · ${f.money(r.order.amount, r.order.currency)}
                                <small class="d-block text-secondary"><#if r.order.course??>${r.order.course.title}<#elseif r.order.product??>${r.order.product.title}</#if></small>
                            </div>
                        </td>
                        <td data-label="${c.t("admin.refunds.col.reason")}">${r.reason?truncate(80)}</td>
                        <td data-label="${c.t("admin.status")}">
                            <span class="tag ${refundTag[r.status?string]!""}">${c.t("admin.refunds.status." + r.status)}</span>
                        </td>
                        <td data-label="" class="text-end">
                            <a href="/admin/refund-requests/${r.id?c}" class="btn btn-sm <#if r.status == "NEW">btn-primary<#else>btn-outline-primary</#if>">${c.t("admin.refunds.open")}</a>
                        </td>
                    </tr>
                </#list>
                </tbody>
            </table>
        </div>

        <@pg.bePager page=page url="/admin/refund-requests" extra=extra/>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-arrow-counterclockwise"></i></div>
            <h2 class="h4"><#if selectedStatus??>${c.t("admin.refunds.emptyStatus")}<#else>${c.t("admin.refunds.empty")}</#if></h2>
        </div>
    </#if>

</@a.admin>

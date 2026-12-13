<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/admin.ftlh" as a>

<#assign orderTitle = c.t("admin.order.title", order.id?c)>
<#assign crumbs = [
{"label": c.t("admin.menu.orders"), "url": "/admin/orders"},
{"label": orderTitle, "url": ""}
]>

<@a.admin title=orderTitle
active="orders"
crumbs=crumbs
topActionUrl="/admin/orders"
topActionLabel=c.t("admin.menu.orders")
topActionIcon="bi-arrow-left">

    <section class="panel mb-3">
        <div class="row g-3">
            <div class="col-sm-6 col-xl-3">
                <div class="panel panel--soft p-3 h-100">
                    <small class="text-secondary fw-bold d-block">${c.t("admin.student")}</small>
                    <b>${order.user.firstName} ${order.user.lastName}</b>
                    <small class="d-block text-secondary">${order.user.email}</small>
                </div>
            </div>

            <div class="col-sm-6 col-xl-3">
                <div class="panel panel--soft p-3 h-100">
                    <#if order.course??>
                        <small class="text-secondary fw-bold d-block">${c.t("admin.orders.itemType.course")}</small>
                        <b>${order.course.title}</b>
                    <#elseif order.product??>
                        <small class="text-secondary fw-bold d-block">${c.t("admin.orders.itemType.product")} · ${c.t("admin.products.type." + order.product.productType)}</small>
                        <b>${order.product.title}</b>
                    </#if>
                </div>
            </div>

            <div class="col-sm-6 col-xl-3">
                <div class="panel panel--soft p-3 h-100">
                    <small class="text-secondary fw-bold d-block">${c.t("admin.amount")}</small>
                    <b class="fs-5">${f.money(order.amount, order.currency)}</b>
                </div>
            </div>

            <div class="col-sm-6 col-xl-3">
                <div class="panel panel--soft p-3 h-100">
                    <small class="text-secondary fw-bold d-block mb-1">${c.t("admin.status")}</small>
                    <#if order.status == "PENDING">
                        <span class="tag tag--warning">${f.label(order.status)}</span>
                    <#elseif order.status == "PAID">
                        <span class="tag tag--success">${f.label(order.status)}</span>
                    <#elseif order.status == "CANCELLED">
                        <span class="tag">${f.label(order.status)}</span>
                    <#elseif order.status == "REFUNDED">
                        <span class="tag tag--danger">${f.label(order.status)}</span>
                    <#else>
                        <span class="tag">${order.status}</span>
                    </#if>
                    <small class="d-block text-secondary mt-2">${c.t("admin.order.created", f.dateTime(order.createdAt))}</small>
                </div>
            </div>
        </div>
    </section>

    <section class="panel">
        <h2 class="panel__title">${c.t("admin.order.subtitle")}</h2>

        <#if events?has_content>
            <ul class="timeline">
                <#list events as event>
                    <#assign act = event.action.name()>
                    <#assign dotClass = (act == "CREATED")?then("timeline__dot--blue", (act == "CANCELLED")?then("timeline__dot--red", "timeline__dot--green"))>
                    <#assign iconClass = (act == "CREATED")?then("bi-plus-lg", (act == "PAID")?then("bi-check-lg", (act == "ACCESS_GRANTED")?then("bi-key", "bi-x-lg")))>
                    <li>
                        <span class="timeline__dot ${dotClass}">
                            <i class="bi ${iconClass}"></i>
                        </span>
                        <div class="min-w-0">
                            <div>
                                <b>${f.label(event.action)}</b>
                                <#if event.oldStatus?? || event.newStatus??>
                                    <span class="tag ms-1">
                                        <#if event.oldStatus??>${f.label(event.oldStatus)}<#else>—</#if>
                                        →
                                        <#if event.newStatus??>${f.label(event.newStatus)}<#else>—</#if>
                                    </span>
                                </#if>
                            </div>
                            <small class="mt-1">
                                ${f.dateTime(event.createdAt)} ·
                                <#if event.actor??>
                                    ${event.actor.firstName} ${event.actor.lastName}, ${event.actor.email}
                                <#else>
                                    ${c.t("admin.order.system")}
                                </#if>
                            </small>
                            <#if event.comment?has_content>
                                <div class="small mt-1">${event.comment}</div>
                            </#if>
                        </div>
                    </li>
                </#list>
            </ul>
        <#else>
            <p class="text-secondary mb-0">${c.t("admin.order.empty")}</p>
        </#if>
    </section>

</@a.admin>
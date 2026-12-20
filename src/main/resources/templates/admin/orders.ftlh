<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/admin.ftlh" as a>
<#import "../macros/pagination.ftlh" as pg>

<#assign pageHeading = selectedStatus???then(
c.t("admin.orders.byStatus", f.label(selectedStatus)?lower_case),
c.t("admin.orders.all")
)>

<@a.admin title=c.t("admin.orders.pageTitle")
pageTitle=pageHeading
active="orders"
hasConfirmModal=true>

    <#if orderPaidSuccess??>
        <div class="be-alert be-alert--success mb-3">
            <i class="bi bi-check-circle"></i>
            <span>${orderPaidSuccess}</span>
        </div>
    </#if>
    <#if orderCancelSuccess??>
        <div class="be-alert be-alert--success mb-3">
            <i class="bi bi-check-circle"></i>
            <span>${orderCancelSuccess}</span>
        </div>
    </#if>
    <#if orderError??>
        <div class="be-alert be-alert--error mb-3">
            <i class="bi bi-exclamation-circle"></i>
            <span>${orderError}</span>
        </div>
    </#if>

    <div class="filter-bar">
        <nav class="nav be-pills" aria-label="${c.t("admin.orders.statusFilter")}">
            <a class="nav-link<#if !selectedStatus??> active</#if>" href="/admin/orders">
                ${c.t("admin.orders.allStatuses")}
            </a>
            <#list statuses as s>
                <a class="nav-link<#if selectedStatus?? && selectedStatus == s> active</#if>"
                   href="/admin/orders?status=${s.name()}">
                    ${f.label(s)}
                </a>
            </#list>
        </nav>
    </div>

    <#if orders?has_content>
        <p class="text-secondary small fw-bold mb-2">${c.t("admin.orders.total", page.totalElements?c)}</p>

        <div class="be-table-wrap mb-3">
            <table class="be-table adm-table be-table--stack be-table--stack-xl be-table--stack-xxl">
                <thead>
                <tr>
                    <th>ID</th>
                    <th>${c.t("admin.student")}</th>
                    <th>${c.t("admin.amount")}</th>
                    <th>${c.t("admin.status")}</th>
                    <th>${c.t("admin.orders.col.item")}</th>
                    <th></th>
                </tr>
                </thead>
                <tbody>
                <#list orders as order>
                    <tr>
                        <td data-label="ID" class="text-secondary">#${order.id?c}</td>
                        <td data-label="${c.t("admin.student")}">
                            <b>${order.user.firstName} ${order.user.lastName}</b>
                            <small class="d-block text-secondary">${order.user.email}</small>
                        </td>
                        <td data-label="${c.t("admin.amount")}" class="fw-bold text-nowrap">
                            ${f.money(order.amount, order.currency)}
                        </td>
                        <td data-label="${c.t("admin.status")}">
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
                        </td>
                        <td data-label="${c.t("admin.orders.col.item")}">
                            <#if order.course??>
                                <span>
                                    <span class="tag tag--blue me-1">${c.t("admin.orders.itemType.course")}</span>
                                    <b>${order.course.title}</b>
                                </span>
                            <#elseif order.product??>
                                <span>
                                    <span class="tag me-1">${c.t("admin.orders.itemType.product")} · ${c.t("admin.products.type." + order.product.productType)}</span>
                                    <b>${order.product.title}</b>
                                </span>
                            </#if>
                        </td>
                        <td data-label="" class="text-end text-nowrap">
                            <div class="row-actions">
                                <#if order.status == "PENDING">
                                    <form method="post"
                                          action="/admin/orders/${order.id?c}/paid"
                                          class="d-inline"
                                          data-single-submit>
                                        <#if _csrf??>
                                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                        </#if>
                                        <#if selectedStatus??>
                                            <input type="hidden" name="status" value="${selectedStatus.name()}"/>
                                        </#if>
                                        <#if page.number gt 0>
                                            <input type="hidden" name="page" value="${page.number?c}"/>
                                        </#if>
                                        <button type="submit" class="btn btn-sm btn-primary">
                                            ${c.t("admin.orders.markPaid")}
                                        </button>
                                    </form>

                                    <form id="cancelOrderForm-${order.id?c}"
                                          method="post"
                                          action="/admin/orders/${order.id?c}/cancel"
                                          class="d-inline">
                                        <#if _csrf??>
                                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                        </#if>
                                        <#if selectedStatus??>
                                            <input type="hidden" name="status" value="${selectedStatus.name()}"/>
                                        </#if>
                                        <#if page.number gt 0>
                                            <input type="hidden" name="page" value="${page.number?c}"/>
                                        </#if>
                                        <button type="button"
                                                class="btn btn-sm btn-outline-danger"
                                                data-bs-toggle="modal"
                                                data-bs-target="#confirmModal"
                                                data-confirm-form="cancelOrderForm-${order.id?c}"
                                                data-confirm-text="${c.t("admin.orders.cancelConfirm", order.id?c)}"
                                                data-confirm-ok="${c.t("admin.orders.cancel")}">
                                            ${c.t("admin.orders.cancel")}
                                        </button>
                                    </form>
                                </#if>

                                <a href="/admin/orders/${order.id?c}"
                                   class="icon-btn"
                                   data-bs-toggle="tooltip"
                                   data-bs-title="${c.t("admin.orders.history")}"
                                   aria-label="${c.t("admin.orders.history")}">
                                    <i class="bi bi-clock-history"></i>
                                </a>
                            </div>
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
        <@pg.pager page=page url="/admin/orders" extra=extra/>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-bag"></i></div>
            <h2 class="h4">
                <#if selectedStatus??>
                    ${c.t("admin.orders.emptyStatus", f.label(selectedStatus))}
                <#else>
                    ${c.t("admin.orders.empty")}
                </#if>
            </h2>
            <#if selectedStatus??>
                <a href="/admin/orders" class="btn btn-outline-primary mt-2">${c.t("admin.reset")}</a>
            </#if>
        </div>
    </#if>

</@a.admin>
<#import "../layout.ftlh" as l>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/pagination.ftlh" as pg>

<@l.main title=c.t("admin.orders.pageTitle")>
    <section class="section">
        <div class="wrap">

            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px;">
                <h2 class="h2" style="margin-bottom: 0;">
                    <#if selectedStatus??>${c.t("admin.orders.byStatus", f.label(selectedStatus)?lower_case)}<#else>${c.t("admin.orders.all")}</#if>
                </h2>
                <span class="muted">${c.t("admin.orders.panel")}</span>
            </div>

            <#if orderPaidSuccess??>
                <div class="alert alert--success" style="margin-bottom: 20px;">
                    ${orderPaidSuccess}
                </div>
            </#if>
            <#if orderCancelSuccess??>
                <div class="alert alert--success" style="margin-bottom: 20px;">
                    ${orderCancelSuccess}
                </div>
            </#if>
            <#if orderError??>
                <div class="alert alert--error" style="margin-bottom: 20px;">
                    ${orderError}
                </div>
            </#if>

            <form method="get" action="/admin/orders" class="card" style="padding: 16px 20px; margin-bottom: 24px;">
                <div style="display: flex; flex-wrap: wrap; gap: 16px; align-items: flex-end;">
                    <div style="flex: 1 1 220px;">
                        <label for="status" style="font-size: 13px; margin-bottom: 4px;">${c.t("admin.orders.statusFilter")}</label>
                        <select id="status" name="status" class="input" style="margin: 0; min-height: 40px; padding: 6px 12px; background: var(--w);">
                            <option value="">${c.t("admin.orders.allStatuses")}</option>
                            <#list statuses as s>
                                <option value="${s.name()}" <#if selectedStatus?? && selectedStatus == s>selected</#if>>
                                    ${f.label(s)}
                                </option>
                            </#list>
                        </select>
                    </div>
                    <div style="display: flex; gap: 8px;">
                        <button type="submit" class="btn btn--primary" style="padding: 8px 18px; font-size: 14px;">${c.t("admin.show")}</button>
                        <#if selectedStatus??>
                            <a href="/admin/orders" class="btn btn-secondary" style="padding: 8px 14px; font-size: 14px;">${c.t("admin.reset")}</a>
                        </#if>
                    </div>
                </div>
            </form>

            <#if orders?has_content>
                <div class="card admin-table-wrap">
                    <table class="admin-table">
                        <thead>
                        <tr>
                            <th>ID</th>
                            <th>${c.t("admin.student")}</th>
                            <th>Email</th>
                            <th>${c.t("admin.course")}</th>
                            <th>${c.t("admin.amount")}</th>
                            <th>${c.t("admin.status")}</th>
                            <th>${c.t("admin.orders.col.date")}</th>
                            <th>${c.t("admin.orders.col.action")}</th>
                        </tr>
                        </thead>

                        <tbody>
                        <#list orders as order>
                            <tr>
                                <td style="color: var(--color-muted);">
                                    #${order.id}
                                </td>

                                <td style="font-weight: 600;">
                                    ${order.user.firstName} ${order.user.lastName}
                                </td>

                                <td>
                                    ${order.user.email}
                                </td>

                                <td>
                                    ${order.course.title}
                                </td>

                                <td style="font-weight: 600;">
                                    ${order.amount} ${order.currency}
                                </td>

                                <td>
                                    <#if order.status == "PENDING">
                                        <span style="color: var(--amber); font-weight: 600;">
                                            ${f.label(order.status)}
                                        </span>
                                    <#elseif order.status == "PAID">
                                        <span style="color: var(--moss); font-weight: 600;">
                                            ${f.label(order.status)}
                                        </span>
                                    <#elseif order.status == "CANCELLED">
                                        <span style="color: var(--color-muted);">
                                            ${f.label(order.status)}
                                        </span>
                                    <#elseif order.status == "REFUNDED">
                                        <span style="color: #C62828;">
                                            ${f.label(order.status)}
                                        </span>
                                    <#else>
                                        ${order.status}
                                    </#if>
                                </td>

                                <td style="color: var(--color-muted);">
                                    ${f.dateTime(order.createdAt)}
                                </td>

                                <td style="text-align: right; white-space: nowrap;">
                                    <#if order.status == "PENDING">
                                        <form method="post"
                                              action="/admin/orders/${order.id?c}/paid"
                                              style="margin: 0; display: inline-block;"
                                              onsubmit="this.querySelector('button').disabled = true; return true;">

                                            <#if _csrf??>
                                                <input type="hidden"
                                                       name="${_csrf.parameterName}"
                                                       value="${_csrf.token}"/>
                                            </#if>
                                            <#if selectedStatus??>
                                                <input type="hidden" name="status" value="${selectedStatus.name()}"/>
                                            </#if>
                                            <#if page.number gt 0>
                                                <input type="hidden" name="page" value="${page.number?c}"/>
                                            </#if>

                                            <button type="submit"
                                                    class="btn btn--primary"
                                                    style="padding: 6px 14px; font-size: 13px;">
                                                ${c.t("admin.orders.markPaid")}
                                            </button>
                                        </form>
                                        <form method="post"
                                              action="/admin/orders/${order.id?c}/cancel"
                                              style="margin: 0; display: inline-block;"
                                              onsubmit="if (!confirm('${c.t("admin.orders.cancelConfirm", order.id?c)?js_string}')) { return false; } this.querySelector('button').disabled = true; return true;">

                                            <#if _csrf??>
                                                <input type="hidden"
                                                       name="${_csrf.parameterName}"
                                                       value="${_csrf.token}"/>
                                            </#if>
                                            <#if selectedStatus??>
                                                <input type="hidden" name="status" value="${selectedStatus.name()}"/>
                                            </#if>
                                            <#if page.number gt 0>
                                                <input type="hidden" name="page" value="${page.number?c}"/>
                                            </#if>

                                            <button type="submit"
                                                    class="btn btn-secondary"
                                                    style="padding: 4px 12px; font-size: 13px; color: #C62828;">
                                                ${c.t("admin.orders.cancel")}
                                            </button>
                                        </form>
                                    </#if>
                                    <a href="/admin/orders/${order.id?c}" class="btn btn-secondary"
                                       style="padding: 4px 12px; font-size: 13px;">${c.t("admin.orders.history")}</a>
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
                <p style="margin: 16px 0 0; font-size: 14px; color: var(--color-muted);">${c.t("admin.orders.total", page.totalElements?c)}</p>
                <@pg.pager page=page url="/admin/orders" extra=extra/>
            <#else>
                <div class="card" style="text-align: center; padding: 48px 20px;">
                    <p style="font-size: 18px; color: var(--color-muted);">
                        <#if selectedStatus??>${c.t("admin.orders.emptyStatus", f.label(selectedStatus))}<#else>${c.t("admin.orders.empty")}</#if>
                    </p>
                </div>
            </#if>

        </div>
    </section>
</@l.main>
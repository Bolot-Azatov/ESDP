<#import "../layout.ftlh" as l>
<#import "../macros/format.ftlh" as f>
<#import "../macros/pagination.ftlh" as pg>

<@l.main title="Управление заказами">
    <section class="section">
        <div class="wrap">

            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px;">
                <h2 class="h2" style="margin-bottom: 0;">
                    <#if selectedStatus??>Заказы: ${f.ruLabel(selectedStatus)?lower_case}<#else>Все заказы</#if>
                </h2>
                <span class="muted">Панель администратора</span>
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
                        <label for="status" style="font-size: 13px; margin-bottom: 4px;">Статус заказа</label>
                        <select id="status" name="status" class="input" style="margin: 0; min-height: 40px; padding: 6px 12px; background: var(--w);">
                            <option value="">Все статусы</option>
                            <#list statuses as s>
                                <option value="${s.name()}" <#if selectedStatus?? && selectedStatus == s>selected</#if>>
                                    ${f.ruLabel(s)}
                                </option>
                            </#list>
                        </select>
                    </div>
                    <div style="display: flex; gap: 8px;">
                        <button type="submit" class="btn btn--primary" style="padding: 8px 18px; font-size: 14px;">Показать</button>
                        <#if selectedStatus??>
                            <a href="/admin/orders" class="btn btn-secondary" style="padding: 8px 14px; font-size: 14px;">Сбросить</a>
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
                            <th>Ученик</th>
                            <th>Email</th>
                            <th>Курс</th>
                            <th>Сумма</th>
                            <th>Статус</th>
                            <th>Дата заказа</th>
                            <th>Действие</th>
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
                                            Ожидает оплаты
                                        </span>
                                    <#elseif order.status == "PAID">
                                        <span style="color: var(--moss); font-weight: 600;">
                                            Оплачен
                                        </span>
                                    <#elseif order.status == "CANCELLED">
                                        <span style="color: var(--color-muted);">
                                            Отменён
                                        </span>
                                    <#elseif order.status == "REFUNDED">
                                        <span style="color: #C62828;">
                                            Возврат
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
                                              style="margin: 0; display: inline-block;">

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
                                                Отметить оплаченным
                                            </button>
                                        </form>
                                        <form method="post"
                                              action="/admin/orders/${order.id?c}/cancel"
                                              style="margin: 0; display: inline-block;"
                                              onsubmit="return confirm('Отменить заказ #${order.id?c}? Доступ к курсу выдан не будет.');">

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
                                                Отменить
                                            </button>
                                        </form>
                                    </#if>
                                    <a href="/admin/orders/${order.id?c}" class="btn btn-secondary"
                                       style="padding: 4px 12px; font-size: 13px;">История</a>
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
                <p style="margin: 16px 0 0; font-size: 14px; color: var(--color-muted);">Всего заказов: ${page.totalElements?c}</p>
                <@pg.pager page=page url="/admin/orders" extra=extra/>
            <#else>
                <div class="card" style="text-align: center; padding: 48px 20px;">
                    <p style="font-size: 18px; color: var(--color-muted);">
                        <#if selectedStatus??>Заказов со статусом «${f.ruLabel(selectedStatus)}» нет<#else>В системе пока нет заказов</#if>
                    </p>
                </div>
            </#if>

        </div>
    </section>
</@l.main>

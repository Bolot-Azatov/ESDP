<#import "../layout.ftlh" as l>
<#import "../macros/format.ftlh" as f>

<@l.main title="Пользователи">
    <section class="section">
        <div class="wrap">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; flex-wrap: wrap; gap: 12px;">
                <div>
                    <span class="eyebrow">Администрирование</span>
                    <h1 class="h2" style="margin-bottom: 0;">Пользователи</h1>
                </div>
                <a href="/admin/orders" class="btn btn-secondary sm">Управление заказами</a>
            </div>

            <!-- Уведомления об операциях -->
            <#if userRoleUpdated??>
                <div class="alert alert--success" style="margin-bottom: 16px;">
                    ${userRoleUpdated}
                </div>
            </#if>
            <#if userStatusUpdated??>
                <div class="alert alert--success" style="margin-bottom: 16px;">
                    ${userStatusUpdated}
                </div>
            </#if>
            <#if userRoleError??>
                <div class="alert alert--error" style="margin-bottom: 16px;">
                    ${userRoleError}
                </div>
            </#if>

            <div style="background: var(--mint); color: var(--moss); padding: 12px 16px; border-radius: 8px; font-size: 14px; margin-bottom: 20px;">
                ℹ️ При смене роли или блокировке активные сессии пользователя завершаются немедленно.
            </div>

            <!-- Форма поиска и фильтрации -->
            <form method="get" action="/admin/users" class="card" style="padding: 16px 20px; margin-bottom: 24px;">
                <div style="display: flex; flex-wrap: wrap; gap: 16px; align-items: flex-end;">
                    <div style="flex: 2 1 240px;">
                        <label for="q" style="font-size: 13px; margin-bottom: 4px;">Поиск по email</label>
                        <input class="input" type="text" id="q" name="q" value="${q!''}" placeholder="Введите часть email..." style="margin: 0; min-height: 40px; padding: 6px 12px;">
                    </div>

                    <div style="flex: 1 1 180px;">
                        <label for="role" style="font-size: 13px; margin-bottom: 4px;">Фильтр роли</label>
                        <select id="role" name="role" class="input" style="margin: 0; min-height: 40px; padding: 6px 12px; background: var(--w);">
                            <option value="">Все роли</option>
                            <#list roles as r>
                                <option value="${r.name()}" <#if selectedRole?? && selectedRole == r>selected</#if>>
                                    <#if r == "STUDENT">Ученик
                                    <#elseif r == "CURATOR">Куратор
                                    <#elseif r == "ADMIN">Администратор
                                    <#else>${r.name()}
                                    </#if>
                                </option>
                            </#list>
                        </select>
                    </div>

                    <div style="display: flex; gap: 8px;">
                        <button type="submit" class="btn btn--primary" style="padding: 8px 18px; font-size: 14px;">Найти</button>
                        <#if (q?has_content) || selectedRole??>
                            <a href="/admin/users" class="btn btn-secondary" style="padding: 8px 14px; font-size: 14px;">Сбросить</a>
                        </#if>
                    </div>
                </div>
            </form>

            <!-- Таблица пользователей -->
            <#if users?has_content>
                <div class="card" style="overflow-x: auto;">
                    <table style="width: 100%; border-collapse: collapse; text-align: left; font-size: 14px;">
                        <thead>
                        <tr style="border-bottom: 2px solid var(--line);">
                            <th style="padding: 12px 10px;">ID</th>
                            <th style="padding: 12px 10px;">Пользователь</th>
                            <th style="padding: 12px 10px;">Email</th>
                            <th style="padding: 12px 10px;">Телефон</th>
                            <th style="padding: 12px 10px; min-width: 200px;">Роль</th>
                            <th style="padding: 12px 10px;">Почта</th>
                            <th style="padding: 12px 10px; min-width: 160px;">Статус</th>
                            <th style="padding: 12px 10px;">Регистрация</th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list users as u>
                            <tr style="border-bottom: 1px solid var(--line);">
                                <td style="padding: 12px 10px; color: var(--color-muted);">#${u.id}</td>
                                <td style="padding: 12px 10px; font-weight: 600;">
                                    ${u.firstName} ${u.lastName}
                                </td>
                                <td style="padding: 12px 10px;">${u.email}</td>
                                <td style="padding: 12px 10px; color: var(--color-muted);">
                                    <#if u.phone?has_content>${u.phone}<#else>—</#if>
                                </td>
                                <td style="padding: 12px 10px;">
                                    <form method="post" action="/admin/users/${u.id}/role" style="display: flex; gap: 6px; align-items: center; margin: 0;">
                                        <#if _csrf??>
                                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                        </#if>
                                        <select name="role" class="input" style="margin: 0; min-height: 32px; padding: 2px 8px; font-size: 13px; background: var(--w); flex: 1;">
                                            <#list roles as r>
                                                <option value="${r.name()}" <#if u.role == r>selected</#if>>
                                                    <#if r == "STUDENT">Ученик
                                                    <#elseif r == "CURATOR">Куратор
                                                    <#elseif r == "ADMIN">Администратор
                                                    <#else>${r.name()}
                                                    </#if>
                                                </option>
                                            </#list>
                                        </select>
                                        <button type="submit" class="btn btn-secondary sm" style="padding: 4px 10px; font-size: 12px;">
                                            OK
                                        </button>
                                    </form>
                                </td>
                                <td style="padding: 12px 10px;">
                                    <#if u.emailVerified>
                                        <span style="color: var(--moss); font-weight: 600;">✓ Да</span>
                                    <#else>
                                        <span style="color: var(--color-muted);">Нет</span>
                                    </#if>
                                </td>
                                <td style="padding: 12px 10px;">
                                    <div style="display: flex; align-items: center; gap: 8px;">
                                        <#if u.active>
                                            <span style="color: var(--moss); font-weight: 600;">Активен</span>
                                            <form method="post" action="/admin/users/${u.id}/toggle-active" style="margin: 0;">
                                                <#if _csrf??>
                                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                                </#if>
                                                <button type="submit" class="btn btn-secondary sm" style="padding: 3px 8px; font-size: 12px; color: #C62828;">
                                                    Заблокировать
                                                </button>
                                            </form>
                                        <#else>
                                            <span style="color: #C62828; font-weight: 600;">Блок</span>
                                            <form method="post" action="/admin/users/${u.id}/toggle-active" style="margin: 0;">
                                                <#if _csrf??>
                                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                                </#if>
                                                <button type="submit" class="btn btn--primary sm" style="padding: 3px 8px; font-size: 12px;">
                                                    Разблокировать
                                                </button>
                                            </form>
                                        </#if>
                                    </div>
                                </td>
                                <td style="padding: 12px 10px; color: var(--color-muted); white-space: nowrap;">
                                    ${f.dateTime(u.createdAt)}
                                </td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                </div>
            <#else>
                <div class="card" style="text-align: center; padding: 48px 20px;">
                    <p style="font-size: 16px; color: var(--color-muted); margin-bottom: 12px;">Пользователи не найдены</p>
                    <a href="/admin/users" class="btn btn-secondary sm">Сбросить фильтры</a>
                </div>
            </#if>
        </div>
    </section>
</@l.main>
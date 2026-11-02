<#import "../layout.ftlh" as l>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/pagination.ftlh" as pg>

<@l.main title=c.t("admin.menu.users")>
    <section class="section">
        <div class="wrap">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; flex-wrap: wrap; gap: 12px;">
                <div>
                    <span class="eyebrow">${c.t("admin.eyebrow")}</span>
                    <h1 class="h2" style="margin-bottom: 0;">${c.t("admin.menu.users")}</h1>
                </div>
                <a href="/admin/orders" class="btn btn-secondary sm">${c.t("admin.users.orders")}</a>
            </div>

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
                 ${c.t("admin.users.sessionNote")}
            </div>

            <form method="get" action="/admin/users" class="card" style="padding: 16px 20px; margin-bottom: 24px;">
                <div style="display: flex; flex-wrap: wrap; gap: 16px; align-items: flex-end;">
                    <div style="flex: 2 1 240px;">
                        <label for="q" style="font-size: 13px; margin-bottom: 4px;">${c.t("admin.users.search")}</label>
                        <input class="input" type="text" id="q" name="q" value="${q!''}" placeholder="${c.t("admin.users.searchPlaceholder")}" style="margin: 0; min-height: 40px; padding: 6px 12px;">
                    </div>

                    <div style="flex: 1 1 180px;">
                        <label for="role" style="font-size: 13px; margin-bottom: 4px;">${c.t("admin.users.roleFilter")}</label>
                        <select id="role" name="role" class="input" style="margin: 0; min-height: 40px; padding: 6px 12px; background: var(--w);">
                            <option value="">${c.t("admin.users.allRoles")}</option>
                            <#list roles as r>
                                <option value="${r.name()}" <#if selectedRole?? && selectedRole == r>selected</#if>>
                                    ${f.label(r)}
                                </option>
                            </#list>
                        </select>
                    </div>

                    <div style="display: flex; gap: 8px;">
                        <button type="submit" class="btn btn--primary" style="padding: 8px 18px; font-size: 14px;">${c.t("admin.users.find")}</button>
                        <#if (q?has_content) || selectedRole??>
                            <a href="/admin/users" class="btn btn-secondary" style="padding: 8px 14px; font-size: 14px;">${c.t("admin.reset")}</a>
                        </#if>
                    </div>
                </div>
            </form>

            <#if users?has_content>
                <div class="card admin-table-wrap">
                    <table class="admin-table">
                        <thead>
                        <tr>
                            <th>ID</th>
                            <th>${c.t("admin.users.col.user")}</th>
                            <th>Email</th>
                            <th>${c.t("admin.users.col.phone")}</th>
                            <th style="min-width: 200px;">${c.t("admin.users.col.role")}</th>
                            <th>${c.t("admin.users.col.mail")}</th>
                            <th style="min-width: 160px;">${c.t("admin.status")}</th>
                            <th>${c.t("admin.users.col.registered")}</th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list users as u>
                            <tr>
                                <td style="color: var(--color-muted);">#${u.id}</td>
                                <td style="font-weight: 600;">
                                    ${u.firstName} ${u.lastName}
                                </td>
                                <td>${u.email}</td>
                                <td style="color: var(--color-muted);">
                                    <#if u.phone?has_content>${u.phone}<#else>—</#if>
                                </td>
                                <td>
                                    <form method="post" action="/admin/users/${u.id}/role" style="display: flex; gap: 6px; align-items: center; margin: 0;">
                                        <#if _csrf??>
                                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                        </#if>
                                        <select name="role" class="input" style="margin: 0; min-height: 32px; padding: 2px 8px; font-size: 13px; background: var(--w); flex: 1;">
                                            <#list roles as r>
                                                <option value="${r.name()}" <#if u.role == r>selected</#if>>
                                                    ${f.label(r)}
                                                </option>
                                            </#list>
                                        </select>
                                        <button type="submit" class="btn btn-secondary sm" style="padding: 4px 10px; font-size: 12px;">
                                            OK
                                        </button>
                                    </form>
                                </td>
                                <td>
                                    <#if u.emailVerified>
                                        <span style="color: var(--moss); font-weight: 600;">✓ ${c.t("admin.yes")}</span>
                                    <#else>
                                        <span style="color: var(--color-muted);">${c.t("admin.no")}</span>
                                    </#if>
                                </td>
                                <td>
                                    <div style="display: flex; align-items: center; gap: 8px;">
                                        <#if u.active>
                                            <span style="color: var(--moss); font-weight: 600;">${c.t("admin.users.active")}</span>
                                            <form method="post" action="/admin/users/${u.id}/toggle-active" style="margin: 0;">
                                                <#if _csrf??>
                                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                                </#if>
                                                <button type="submit" class="btn btn-secondary sm" style="padding: 3px 8px; font-size: 12px; color: #C62828;">
                                                    ${c.t("admin.block")}
                                                </button>
                                            </form>
                                        <#else>
                                            <span style="color: #C62828; font-weight: 600;">${c.t("admin.users.blocked")}</span>
                                            <form method="post" action="/admin/users/${u.id}/toggle-active" style="margin: 0;">
                                                <#if _csrf??>
                                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                                </#if>
                                                <button type="submit" class="btn btn--primary sm" style="padding: 3px 8px; font-size: 12px;">
                                                    ${c.t("admin.users.unblock")}
                                                </button>
                                            </form>
                                        </#if>
                                    </div>
                                </td>
                                <td style="color: var(--color-muted); white-space: nowrap;">
                                    ${f.dateTime(u.createdAt)}
                                </td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                </div>

                <#assign extra = "">
                <#if q?has_content>
                    <#assign extra = extra + "q=" + q?url + "&">
                </#if>
                <#if selectedRole??>
                    <#assign extra = extra + "role=" + selectedRole.name() + "&">
                </#if>
                <p style="margin: 16px 0 0; font-size: 14px; color: var(--color-muted);">${c.t("admin.users.total", page.totalElements?c)}</p>
                <@pg.pager page=page url="/admin/users" extra=extra/>
            <#else>
                <div class="card" style="text-align: center; padding: 48px 20px;">
                    <p style="font-size: 16px; color: var(--color-muted); margin-bottom: 12px;">${c.t("admin.users.empty")}</p>
                    <a href="/admin/users" class="btn btn-secondary sm">${c.t("admin.users.resetFilters")}</a>
                </div>
            </#if>
        </div>
    </section>
</@l.main>

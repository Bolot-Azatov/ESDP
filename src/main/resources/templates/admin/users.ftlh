<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/admin.ftlh" as a>
<#import "../macros/pagination.ftlh" as pg>

<@a.admin title=c.t("admin.menu.users")
active="users"
topActionUrl="/admin/orders"
topActionLabel=c.t("admin.users.orders")
topActionIcon="bi-bag">

    <#if userRoleUpdated??>
        <div class="be-alert be-alert--success mb-3">
            <i class="bi bi-check-circle"></i>
            <span>${userRoleUpdated}</span>
        </div>
    </#if>
    <#if userStatusUpdated??>
        <div class="be-alert be-alert--success mb-3">
            <i class="bi bi-check-circle"></i>
            <span>${userStatusUpdated}</span>
        </div>
    </#if>
    <#if userRoleError??>
        <div class="be-alert be-alert--error mb-3">
            <i class="bi bi-exclamation-circle"></i>
            <span>${userRoleError}</span>
        </div>
    </#if>

    <div class="be-alert be-alert--info mb-3">
        <i class="bi bi-shield-lock"></i>
        <span>${c.t("admin.users.sessionNote")}</span>
    </div>

    <form class="filter-bar" method="get" action="/admin/users">
        <div class="search">
            <i class="bi bi-search"></i>
            <input type="search"
                   class="form-control"
                   id="q"
                   name="q"
                   value="${q!''}"
                   placeholder="${c.t("admin.users.searchPlaceholder")}"
                   aria-label="${c.t("admin.users.search")}">
        </div>

        <select class="form-select" id="role" name="role" aria-label="${c.t("admin.users.roleFilter")}">
            <option value="">${c.t("admin.users.allRoles")}</option>
            <#list roles as r>
                <option value="${r.name()}" <#if selectedRole?? && selectedRole == r>selected</#if>>
                    ${f.label(r)}
                </option>
            </#list>
        </select>

        <button type="submit" class="btn btn-primary">${c.t("admin.users.find")}</button>
        <#if (q?has_content) || selectedRole??>
            <a href="/admin/users" class="btn btn-outline-primary">${c.t("admin.reset")}</a>
        </#if>
    </form>

    <#if users?has_content>
        <p class="text-secondary small fw-bold mb-2">${c.t("admin.users.total", page.totalElements?c)}</p>

        <div class="be-table-wrap mb-3">
            <table class="be-table adm-table be-table--stack be-table--stack-xl be-table--stack-xxl">
                <thead>
                <tr>
                    <th>ID</th>
                    <th>${c.t("admin.users.col.user")}</th>
                    <th>${c.t("admin.users.col.phone")}</th>
                    <th>${c.t("admin.users.col.role")}</th>
                    <th>${c.t("admin.users.col.mail")}</th>
                    <th>${c.t("admin.status")}</th>
                    <th>${c.t("admin.users.col.registered")}</th>
                </tr>
                </thead>
                <tbody>
                <#list users as u>
                    <#assign fIn = (u.firstName?has_content)?then(u.firstName?substring(0, 1)?upper_case, "")>
                    <#assign lIn = (u.lastName?has_content)?then(u.lastName?substring(0, 1)?upper_case, "")>
                    <#assign uInitials = (fIn + lIn)>
                    <#if !uInitials?has_content><#assign uInitials = "U"></#if>
                    <tr>
                        <td data-label="ID" class="text-secondary">#${u.id?c}</td>
                        <td data-label="${c.t("admin.users.col.user")}">
                            <div class="d-flex align-items-center gap-2">
                                <span class="avatar avatar--sm<#if u.role != 'STUDENT'> avatar--dark</#if>">${uInitials}</span>
                                <div class="min-w-0">
                                    <b>${u.firstName} ${u.lastName}</b>
                                    <small class="d-block text-secondary">${u.email}</small>
                                </div>
                            </div>
                        </td>
                        <td data-label="${c.t("admin.users.col.phone")}" class="text-nowrap">
                            <#if u.phone?has_content>${u.phone}<#else>—</#if>
                        </td>
                        <td data-label="${c.t("admin.users.col.role")}">
                            <form method="post" action="/admin/users/${u.id?c}/role" class="d-flex gap-1" style="min-width:180px">
                                <#if _csrf??>
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                </#if>
                                <select name="role" class="form-select form-select-sm" aria-label="${c.t("admin.users.col.role")}" data-role-select>
                                    <#list roles as r>
                                        <option value="${r.name()}" <#if u.role == r>selected</#if>>
                                            ${f.label(r)}
                                        </option>
                                    </#list>
                                </select>
                                <button type="submit" class="btn btn-sm btn-outline-primary d-none" data-role-save>OK</button>
                            </form>
                        </td>
                        <td data-label="${c.t("admin.users.col.mail")}">
                            <#if u.emailVerified>
                                <span class="dot-status dot-status--success">${c.t("admin.yes")}</span>
                            <#else>
                                <span class="dot-status">${c.t("admin.no")}</span>
                            </#if>
                        </td>
                        <td data-label="${c.t("admin.status")}">
                            <#if u.active>
                                <span class="tag tag--success">${c.t("admin.users.active")}</span>
                                <form method="post" action="/admin/users/${u.id?c}/toggle-active" class="mt-1">
                                    <#if _csrf??>
                                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                    </#if>
                                    <button type="submit" class="link-btn small text-danger">
                                        ${c.t("admin.block")}
                                    </button>
                                </form>
                            <#else>
                                <span class="tag tag--danger">${c.t("admin.users.blocked")}</span>
                                <form method="post" action="/admin/users/${u.id?c}/toggle-active" class="mt-1">
                                    <#if _csrf??>
                                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                    </#if>
                                    <button type="submit" class="link-btn small text-primary">
                                        ${c.t("admin.users.unblock")}
                                    </button>
                                </form>
                            </#if>
                        </td>
                        <td data-label="${c.t("admin.users.col.registered")}" class="text-nowrap small text-secondary">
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
        <@pg.pager page=page url="/admin/users" extra=extra/>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-people"></i></div>
            <h2 class="h4">${c.t("admin.users.empty")}</h2>
            <#if (q?has_content) || selectedRole??>
                <a href="/admin/users" class="btn btn-outline-primary mt-2">${c.t("admin.users.resetFilters")}</a>
            </#if>
        </div>
    </#if>

</@a.admin>
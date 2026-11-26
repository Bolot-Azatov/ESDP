<#import "macros/cabinet.ftlh" as c>
<#import "macros/format.ftlh" as f>

<#assign statusTag = {"WAITING_CURATOR":"tag--warning","ANSWERED":"tag--success"}>
<#assign status = thread.status?string>

<@c.cabinet title=thread.subject active="messages" redesign=true>

    <div class="d-flex flex-wrap align-items-center gap-2 mb-3">
        <a href="/cabinet/messages" class="cab-top__link">${c.t("cabinet.messages.all")}</a>
        <span class="tag ${statusTag[status]!""} ms-2">${c.t("cabinet.thread.status." + status)}</span>
        <#if thread.moduleItem??>
            <a href="/learn/${thread.moduleItem.module.course.id}/lessons/${thread.moduleItem.id}" class="btn btn-sm btn-outline-primary ms-auto">
                <i class="bi bi-box-arrow-up-right me-1"></i> ${c.t("cabinet.messages.openLesson")}
            </a>
        </#if>
    </div>

    <section class="be-table-wrap">
        <div class="chat">
            <#list thread.messages as m>
                <#if m.sender.id == thread.student.id>
                    <div class="msg msg--student">
                        <div class="msg__head"><b>${m.sender.firstName} ${m.sender.lastName}</b> · ${f.dateTime(m.createdAt)}</div>
                        <div class="msg__body">${m.message}</div>
                    </div>
                <#else>
                    <#assign initials = (m.sender.firstName?has_content)?then(m.sender.firstName?substring(0, 1)?upper_case, "") + (m.sender.lastName?has_content)?then(m.sender.lastName?substring(0, 1)?upper_case, "")>
                    <#assign role = (m.sender.role == "ADMIN")?then("ADMIN", "CURATOR")>
                    <div class="msg msg--staff">
                        <div class="msg__head">
                            <span class="avatar avatar--sm avatar--dark">${initials}</span>
                            <b>${m.sender.firstName} ${m.sender.lastName}</b>
                            <span class="tag tag--blue py-0">${c.t("cabinet.thread.role." + role)}</span>
                            · ${f.dateTime(m.createdAt)}
                        </div>
                        <div class="msg__body">${m.message}</div>
                    </div>
                </#if>
            </#list>
        </div>

        <#if replyError??>
            <div class="be-alert be-alert--error mx-3"><i class="bi bi-exclamation-circle"></i><span>${replyError}</span></div>
        </#if>

        <#if status != "CLOSED">
            <form class="reply-box" method="post" action="/cabinet/messages/${thread.id}">
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>
                <label for="replyText" class="visually-hidden">${c.t("cabinet.thread.placeholder")}</label>
                <textarea class="form-control" id="replyText" name="text" rows="2" required placeholder="${c.t("cabinet.thread.placeholder")}"></textarea>
                <button type="submit" class="btn btn-primary flex-shrink-0"><i class="bi bi-send me-1"></i> ${c.t("cabinet.thread.send")}</button>
            </form>
        <#else>
            <div class="reply-box justify-content-center text-secondary fw-bold">
                <i class="bi bi-lock me-1"></i> ${c.t("cabinet.thread.closed")}
            </div>
        </#if>
    </section>

</@c.cabinet>

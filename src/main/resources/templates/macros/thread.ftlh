<#import "format.ftlh" as f>
<#import "i18n.ftlh" as i>

<#-- Подписи переписки на языке пользователя: student=true — ключи cabinet.thread.* (118.4),
     иначе ключи куратора curator.thread.* (124.2) -->
<#function msg key student>
    <#return i.t((student?then("cabinet", "curator")) + ".thread." + key)>
</#function>

<#-- Инициалы автора сообщения для аватара -->
<#function initials user>
    <#local first = (user.firstName!"")?trim>
    <#local last = (user.lastName!"")?trim>
    <#local result = (first?has_content)?then(first?substring(0, 1), "") + (last?has_content)?then(last?substring(0, 1), "")>
    <#return result?has_content?then(result?upper_case, "?")>
</#function>

<#-- Статус вопроса (25: метки нового дизайна) -->
<#macro status value student=false>
    <#local cls = {"OPEN": "tag--blue", "WAITING_CURATOR": "tag--warning", "ANSWERED": "tag--success"}>
    <span class="tag ${cls[value?string]!""}">${msg("status." + value?string, student)}</span>
</#macro>

<#-- Переписка в новом дизайне (25). Свои сообщения справа, собеседника слева:
     в кабинете куратора (student=false) справа куратор и администратор, слева ученик;
     у ученика (student=true) наоборот — классы msg--student / msg--staff из cabinet.css.
     action — куда отправлять ответ; форма скрыта у закрытого вопроса. -->
<#macro thread thread action student=false>
    <div class="chat<#if !student> chat--curator</#if>">
        <#local lastDay = "">
        <#list thread.messages as m>
            <#local day = f.date(m.createdAt)>
            <#if day != lastDay>
                <div class="chat-day">${f.dayMonth(m.createdAt)}</div>
                <#local lastDay = day>
            </#if>
            <#local fromStudent = m.sender.id == thread.student.id>
            <#if student>
                <#local cls = fromStudent?then("msg--student", "msg--staff")>
            <#else>
                <#local cls = fromStudent?then("msg--theirs", "msg--mine")>
            </#if>
            <#local time = m.createdAt.hour?string("00") + ":" + m.createdAt.minute?string("00")>
            <div class="msg ${cls}">
                <div class="msg__head">
                    <#if fromStudent>
                        <#if !student><span class="avatar avatar--sm">${initials(m.sender)}</span></#if>
                        <b>${m.sender.firstName} ${m.sender.lastName}</b> · ${time}
                    <#else>
                        <b>${m.sender.firstName} ${m.sender.lastName}</b>
                        <span class="tag tag--blue py-0">${msg("role." + (m.sender.role == "ADMIN")?then("ADMIN", "CURATOR"), student)}</span> · ${time}
                    </#if>
                </div>
                <div class="msg__body">${m.message}</div>
            </div>
        </#list>
    </div>

    <#if replyError??>
        <div class="be-alert be-alert--error mx-3 mb-3" role="alert"><i class="bi bi-exclamation-circle"></i><span>${replyError}</span></div>
    </#if>

    <#if thread.status != "CLOSED">
        <form class="reply-box" method="post" action="${action}">
            <#if _csrf??>
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            </#if>
            <label for="replyText" class="visually-hidden">${msg("placeholder", student)}</label>
            <textarea class="form-control" id="replyText" name="text" rows="2" required placeholder="${msg("placeholder", student)}"></textarea>
            <button type="submit" class="btn btn-primary flex-shrink-0"><i class="bi bi-send me-1"></i> ${msg("send", student)}</button>
        </form>
    <#else>
        <div class="reply-box justify-content-center text-secondary fw-bold"><i class="bi bi-lock me-1"></i> ${msg("closed", student)}</div>
    </#if>
</#macro>

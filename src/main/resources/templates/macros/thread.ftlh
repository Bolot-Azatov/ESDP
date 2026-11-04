<#import "format.ftlh" as f>
<#import "i18n.ftlh" as i>

<#-- Подписи переписки на языке пользователя: student=true — ключи cabinet.thread.* (118.4),
     иначе ключи куратора curator.thread.* (124.2) -->
<#function msg key student>
    <#return i.t((student?then("cabinet", "curator")) + ".thread." + key)>
</#function>

<#macro status value student=false>
    <span class="msg-status msg-status--${value?string?lower_case}">${msg("status." + value?string, student)}</span>
</#macro>

<#-- Переписка: сообщения автора вопроса справа, остальных слева.
     action — куда отправлять ответ; форма скрыта у закрытого вопроса. -->
<#macro thread thread action student=false>
    <div class="msg-thread">
        <#list thread.messages as m>
            <#assign mine = m.sender.id == thread.student.id>
            <div class="msg <#if mine>msg--student<#else>msg--staff</#if>">
                <div class="msg__head">
                    <b>${m.sender.firstName} ${m.sender.lastName}</b>
                    <#if !mine>
                        <span class="msg__role">${msg("role." + (m.sender.role == "ADMIN")?then("ADMIN", "CURATOR"), student)}</span>
                    </#if>
                    <span class="msg__date">${f.dateTime(m.createdAt)}</span>
                </div>
                <p class="msg__text">${m.message}</p>
            </div>
        </#list>
    </div>

    <#if replyError??>
        <div class="alert alert--error">${replyError}</div>
    </#if>

    <#if thread.status != "CLOSED">
        <form method="post" action="${action}" class="msg-form">
            <#if _csrf??>
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            </#if>
            <textarea class="input" name="text" rows="4" required placeholder="${msg("placeholder", student)}"></textarea>
            <button type="submit" class="btn btn--primary">${msg("send", student)}</button>
        </form>
    <#else>
        <p class="msg-closed">${msg("closed", student)}</p>
    </#if>
</#macro>

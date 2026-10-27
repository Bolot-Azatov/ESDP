<#import "format.ftlh" as f>

<#function statusLabel status>
    <#switch status?string>
        <#case "OPEN"><#return "Открыт">
        <#case "WAITING_CURATOR"><#return "Ждёт ответа">
        <#case "ANSWERED"><#return "Отвечено">
        <#case "CLOSED"><#return "Закрыт">
        <#default><#return status?string>
    </#switch>
</#function>

<#macro status value>
    <span class="msg-status msg-status--${value?string?lower_case}">${statusLabel(value)}</span>
</#macro>

<#-- Переписка: сообщения автора вопроса справа, остальных слева.
     action — куда отправлять ответ; форма скрыта у закрытого вопроса. -->
<#macro thread thread action>
    <div class="msg-thread">
        <#list thread.messages as m>
            <#assign mine = m.sender.id == thread.student.id>
            <div class="msg <#if mine>msg--student<#else>msg--staff</#if>">
                <div class="msg__head">
                    <b>${m.sender.firstName} ${m.sender.lastName}</b>
                    <#if !mine>
                        <span class="msg__role"><#if m.sender.role == "ADMIN">администратор<#else>куратор</#if></span>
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
            <textarea class="input" name="text" rows="4" required placeholder="Ваше сообщение"></textarea>
            <button type="submit" class="btn btn--primary">Отправить</button>
        </form>
    <#else>
        <p class="msg-closed">Вопрос закрыт, писать в него больше нельзя.</p>
    </#if>
</#macro>

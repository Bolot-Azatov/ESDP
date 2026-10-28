<#import "macros/cabinet.ftlh" as c>
<#import "macros/thread.ftlh" as t>

<@c.cabinet title=thread.subject active="messages" css="messages.css">

    <div class="msg-bar">
        <a href="/cabinet/messages">← Все сообщения</a>
        <@t.status thread.status/>
        <#if thread.moduleItem??>
            <a href="/learn/${thread.moduleItem.module.course.id}/lessons/${thread.moduleItem.id}">Открыть урок</a>
        </#if>
    </div>

    <div class="card">
        <@t.thread thread=thread action="/cabinet/messages/${thread.id}"/>
    </div>

</@c.cabinet>

<#import "macros/cabinet.ftlh" as c>
<#import "macros/thread.ftlh" as t>

<@c.cabinet title=thread.subject active="messages" css="messages.css">

    <div class="msg-bar">
        <a href="/cabinet/messages">${c.t("cabinet.messages.all")}</a>
        <@t.status value=thread.status student=true/>
        <#if thread.moduleItem??>
            <a href="/learn/${thread.moduleItem.module.course.id}/lessons/${thread.moduleItem.id}">${c.t("cabinet.messages.openLesson")}</a>
        </#if>
    </div>

    <div class="card">
        <@t.thread thread=thread action="/cabinet/messages/${thread.id}" student=true/>
    </div>

</@c.cabinet>

<#import "macros/cabinet.ftlh" as c>
<#import "macros/format.ftlh" as f>
<#import "macros/thread.ftlh" as t>

<@c.cabinet title="Сообщения" active="messages" css="messages.css">

    <#if threads?has_content>
        <div class="card msg-list">
            <#list threads as th>
                <a class="msg-list__row" href="/cabinet/messages/${th.id}">
                    <span class="msg-list__subject">${th.subject}</span>
                    <@t.status th.status/>
                    <span class="msg-list__date">${f.dateTime(th.updatedAt)}</span>
                </a>
            </#list>
        </div>
    <#else>
        <div class="card msg-empty">
            <p>Вопросов пока нет. Задать вопрос куратору можно внизу любого урока.</p>
            <a href="/cabinet/courses" class="btn btn--primary">Мои курсы</a>
        </div>
    </#if>

</@c.cabinet>

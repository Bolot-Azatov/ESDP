<#import "macros/cabinet.ftlh" as c>
<#import "macros/format.ftlh" as f>
<#import "macros/thread.ftlh" as t>
<#import "macros/pagination.ftlh" as pg>

<@c.cabinet title=c.t("cabinet.menu.messages") active="messages" css="messages.css">

    <#if threads?has_content>
        <div class="card msg-list">
            <#list threads as th>
                <a class="msg-list__row" href="/cabinet/messages/${th.id}">
                    <span class="msg-list__subject">${th.subject}</span>
                    <@t.status value=th.status student=true/>
                    <span class="msg-list__date">${f.dateTime(th.updatedAt)}</span>
                </a>
            </#list>
        </div>
        <@pg.pager page=page url="/cabinet/messages"/>
    <#else>
        <div class="card msg-empty">
            <p>${c.t("cabinet.messages.empty")}</p>
            <a href="/cabinet/courses" class="btn btn--primary">${c.t("cabinet.menu.courses")}</a>
        </div>
    </#if>

</@c.cabinet>

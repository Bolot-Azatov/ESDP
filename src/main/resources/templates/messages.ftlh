<#import "macros/cabinet.ftlh" as c>
<#import "macros/format.ftlh" as f>
<#import "macros/thread.ftlh" as t>
<#import "macros/pagination.ftlh" as pg>

<@c.cabinet title=c.t("cabinet.menu.messages") active="messages" redesign=true>

    <#if threads?has_content>
        <div class="be-alert be-alert--info mb-3">
            <i class="bi bi-info-circle"></i>
            <span>${c.t("cabinet.messages.hint")}</span>
        </div>

        <div class="be-table-wrap thread-list mb-3">
            <#list threads as th>
                <a href="/cabinet/messages/${th.id}">
                    <span class="avatar<#if th.status == "ANSWERED"> avatar--dark</#if>"><i class="bi bi-chat-dots"></i></span>
                    <div class="min-w-0">
                        <div class="thread-list__subject text-truncate">${th.subject}</div>
                        <div class="thread-list__meta">${f.dateTime(th.updatedAt)}</div>
                    </div>
                    <span class="ms-auto flex-shrink-0"><@t.status value=th.status student=true/></span>
                    <i class="bi bi-chevron-right"></i>
                </a>
            </#list>
        </div>
        <@pg.bePager page=page url="/cabinet/messages"/>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-chat-dots"></i></div>
            <h3 class="h4">${c.t("cabinet.messages.emptyTitle")}</h3>
            <p>${c.t("cabinet.messages.hint")}</p>
            <a href="/cabinet/courses" class="btn btn-primary">${c.t("cabinet.menu.courses")} <i class="bi bi-arrow-right ms-1"></i></a>
        </div>
    </#if>

</@c.cabinet>

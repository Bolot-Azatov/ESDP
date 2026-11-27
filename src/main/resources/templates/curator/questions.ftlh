<#import "../macros/curator.ftlh" as cur>
<#import "../macros/i18n.ftlh" as i>
<#import "../macros/format.ftlh" as f>
<#import "../macros/thread.ftlh" as t>
<#import "../macros/pagination.ftlh" as pg>

<#assign currentTab = tab!"all">
<#assign tabExtra = (currentTab == "all")?then("", "status=" + currentTab + "&")>

<@cur.curator title=i.t("curator.questions.title") active="questions">

    <nav class="nav be-pills mb-3" aria-label="${i.t("curator.questions.tabs")}">
        <a class="nav-link<#if currentTab == "all"> active</#if>" href="/curator/questions"<#if currentTab == "all"> aria-current="page"</#if>>${i.t("curator.questions.tabAll")}</a>
        <a class="nav-link<#if currentTab == "waiting"> active</#if>" href="/curator/questions?status=waiting"<#if currentTab == "waiting"> aria-current="page"</#if>>${i.t("curator.questions.tabWaiting")}<#if (curatorWaitingQuestions!0) gt 0> <span class="count-badge ms-1">${curatorWaitingQuestions?c}</span></#if></a>
        <a class="nav-link<#if currentTab == "closed"> active</#if>" href="/curator/questions?status=closed"<#if currentTab == "closed"> aria-current="page"</#if>>${i.t("curator.questions.tabClosed")}</a>
    </nav>

    <#if threads?has_content>
        <div class="be-table-wrap q-list mb-3">
            <#list threads as th>
                <a href="/curator/questions/${th.id?c}"<#if th.status == "WAITING_CURATOR"> class="is-waiting"</#if>>
                    <span class="avatar">${t.initials(th.student)}</span>
                    <div class="min-w-0">
                        <div class="q-list__subject text-truncate">${th.subject}</div>
                        <div class="q-list__meta">${th.student.firstName} ${th.student.lastName} · ${f.dateTime(th.updatedAt)}</div>
                    </div>
                    <span class="ms-auto flex-shrink-0"><@t.status th.status/></span>
                    <i class="bi bi-chevron-right"></i>
                </a>
            </#list>
        </div>

        <@pg.bePager page=page url="/curator/questions" extra=tabExtra/>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-chat-dots"></i></div>
            <h3 class="h4">${i.t("curator.questions.empty")}</h3>
        </div>
    </#if>

</@cur.curator>

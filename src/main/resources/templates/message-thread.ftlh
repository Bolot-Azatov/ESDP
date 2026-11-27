<#import "macros/cabinet.ftlh" as c>
<#import "macros/thread.ftlh" as t>

<@c.cabinet title=thread.subject active="messages" redesign=true>

    <div class="d-flex flex-wrap align-items-center gap-2 mb-3">
        <a href="/cabinet/messages" class="cab-top__link">${c.t("cabinet.messages.all")}</a>
        <span class="ms-2"><@t.status value=thread.status student=true/></span>
        <#if thread.moduleItem??>
            <a href="/learn/${thread.moduleItem.module.course.id}/lessons/${thread.moduleItem.id}" class="btn btn-sm btn-outline-primary ms-auto">
                <i class="bi bi-box-arrow-up-right me-1"></i> ${c.t("cabinet.messages.openLesson")}
            </a>
        </#if>
    </div>

    <section class="be-table-wrap">
        <@t.thread thread=thread action="/cabinet/messages/${thread.id?c}" student=true/>
    </section>

</@c.cabinet>

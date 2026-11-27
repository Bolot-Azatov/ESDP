<#import "../macros/curator.ftlh" as cur>
<#import "../macros/i18n.ftlh" as i>
<#import "../macros/thread.ftlh" as t>

<@cur.curator title=thread.subject active="questions" back="/curator/questions" backLabel=i.t("curator.question.all")>

    <div class="d-flex flex-wrap align-items-center gap-2 mb-3">
        <@t.status thread.status/>
        <span class="text-secondary small"><i class="bi bi-person me-1"></i>${i.t("curator.question.from", thread.student.firstName + " " + thread.student.lastName, thread.student.email)}</span>
        <#if thread.moduleItem??>
            <span class="text-secondary small"><i class="bi bi-journal-text me-1"></i>
                <#-- Уроки открываются только с доступом к курсу, у куратора его обычно нет -->
                <#if currentUser?? && currentUser.role == "ADMIN">
                    <a href="/learn/${thread.moduleItem.module.course.id?c}/lessons/${thread.moduleItem.id?c}">${i.t("curator.question.lesson", thread.moduleItem.title)}</a>
                <#else>
                    ${i.t("curator.question.lessonCourse", thread.moduleItem.title, thread.moduleItem.module.course.title)}
                </#if>
            </span>
        </#if>
        <#if thread.status != "CLOSED">
            <form method="post" action="/curator/questions/${thread.id?c}/close" class="ms-auto">
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>
                <button type="submit" class="btn btn-sm btn-outline-primary"><i class="bi bi-lock me-1"></i> ${i.t("curator.question.close")}</button>
            </form>
        </#if>
    </div>

    <section class="be-table-wrap">
        <@t.thread thread=thread action="/curator/questions/${thread.id?c}"/>
    </section>

</@cur.curator>

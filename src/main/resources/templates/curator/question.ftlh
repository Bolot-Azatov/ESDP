<#import "../layout.ftlh" as l>
<#import "../macros/thread.ftlh" as t>

<@l.main title="Вопросы">
    <link rel="stylesheet" href="/css/messages.css">
    <section class="section">
        <div class="wrap">
            <span class="eyebrow">Вопрос от ${thread.student.firstName} ${thread.student.lastName} · ${thread.student.email}</span>
            <h1 class="h2">${thread.subject}</h1>

            <div class="msg-bar">
                <a href="/curator/questions">← Все вопросы</a>
                <@t.status thread.status/>
                <#if thread.moduleItem??>
                    <#-- Уроки открываются только с доступом к курсу, у куратора его обычно нет -->
                    <#if currentUser?? && currentUser.role == "ADMIN">
                        <a href="/learn/${thread.moduleItem.module.course.id}/lessons/${thread.moduleItem.id}">
                            Урок: ${thread.moduleItem.title}
                        </a>
                    <#else>
                        <span>Урок: ${thread.moduleItem.title} (${thread.moduleItem.module.course.title})</span>
                    </#if>
                </#if>
                <#if thread.status != "CLOSED">
                    <form method="post" action="/curator/questions/${thread.id}/close" class="msg-bar__close">
                        <#if _csrf??>
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                        </#if>
                        <button type="submit" class="btn btn-secondary sm">Закрыть вопрос</button>
                    </form>
                </#if>
            </div>

            <div class="card">
                <@t.thread thread=thread action="/curator/questions/${thread.id}"/>
            </div>
        </div>
    </section>
</@l.main>

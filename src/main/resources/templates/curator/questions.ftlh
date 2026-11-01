<#import "../layout.ftlh" as l>
<#import "../macros/format.ftlh" as f>
<#import "../macros/thread.ftlh" as t>
<#import "../macros/pagination.ftlh" as pg>

<@l.main title="Вопросы">
    <link rel="stylesheet" href="/css/messages.css">
    <section class="section">
        <div class="wrap">
            <span class="eyebrow">Кабинет куратора</span>
            <h1 class="h2">Вопросы учеников</h1>

            <#if threads?has_content>
                <div class="card msg-list">
                    <#list threads as th>
                        <a class="msg-list__row msg-list__row--curator" href="/curator/questions/${th.id}">
                            <span>
                                <span class="msg-list__subject">${th.subject}</span>
                                <span class="msg-list__student">${th.student.firstName} ${th.student.lastName}</span>
                            </span>
                            <@t.status th.status/>
                            <span class="msg-list__date">${f.dateTime(th.updatedAt)}</span>
                        </a>
                    </#list>
                </div>
                <@pg.pager page=page url="/curator/questions"/>
            <#else>
                <div class="card msg-empty">
                    <p>Вопросов от учеников пока нет.</p>
                </div>
            </#if>
        </div>
    </section>
</@l.main>

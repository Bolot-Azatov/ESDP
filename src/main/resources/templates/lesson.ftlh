<#import "layout.ftlh" as l>
<#import "macros/lesson.ftlh" as ln>

<@l.main title="${item.title}">
    <section class="section lesson-page">
        <div class="wrap lesson-layout">
            <aside class="lesson-sidebar card">
                <a href="/cabinet" class="back-link lesson-back">← В личный кабинет</a>
                <@ln.lessonNav structure=structure currentItem=item completedIds=completedIds/>
            </aside>

            <main class="lesson-main card">
                <header class="lesson-header">
                    <span class="eyebrow">Модуль ${moduleView.number}. ${moduleView.module.title}</span>
                    <h1 class="h2">${item.title}</h1>
                </header>

                <#if item.videoUrl?has_content>
                    <div class="lesson-video">
                        <iframe src="${item.videoUrl}" allowfullscreen></iframe>
                    </div>
                </#if>

                <#if item.content?has_content>
                    <div class="lesson-text">
                        <#list item.content?split("\n") as p>
                            <#if p?has_content>
                                <p>${p}</p>
                            </#if>
                        </#list>
                    </div>
                </#if>

                <footer class="lesson-footer">
                    <#if nextItem??>
                        <a href="/learn/${structure.course.id}/lessons/${nextItem.id}" class="btn btn--primary lesson-next-btn">
                            Следующий урок →
                        </a>
                    <#else>
                        <div class="lesson-completed-box">
                            <span class="lesson-completed-msg">Вы прошли все уроки курса</span>
                            <a href="/cabinet" class="btn btn-secondary sm">В личный кабинет</a>
                        </div>
                    </#if>
                </footer>
            </main>
        </div>
    </section>
</@l.main>
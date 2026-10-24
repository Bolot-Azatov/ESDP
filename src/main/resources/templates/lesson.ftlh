<#import "macros/lesson.ftlh" as ln>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${item.title} · Brain Ecology</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
<input type="checkbox" id="toc-check" class="toc-check">

<header class="lesson-bar">
    <div class="lesson-bar__inner">
        <a class="lesson-bar__back" href="/cabinet">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M19 12H5M11 6l-6 6 6 6"/></svg>
            В кабинет
        </a>
        <span class="lesson-bar__sep" aria-hidden="true"></span>
        <span class="lesson-bar__title">${structure.course.title}</span>
        <div class="lesson-bar__progress">
            <div class="bar"><i style="width:${progressPercent}%"></i></div>
            <span>${progressPercent}%</span>
        </div>
        <label for="toc-check" class="btn btn-secondary sm toc-toggle">Программа курса</label>
    </div>
</header>

<div class="learn lesson-layout">
    <aside class="lesson-sidebar card">
        <div class="toc__label">Программа · ${structure.modules?size} модулей</div>
        <@ln.lessonNav structure=structure currentItem=item completedIds=completedIds/>
    </aside>

    <main class="lesson lesson-main card">
        <header class="lesson-header">
            <span class="eyebrow">Модуль ${module.number}. ${module.module.title}</span>
            <h1 class="h2">${item.title}</h1>
        </header>

        <#if module.module.goal?has_content>
            <div class="goal">
                <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="12" cy="12" r="9"/><circle cx="12" cy="12" r="4"/></svg>
                <span><b>Цель модуля:</b> ${module.module.goal}</span>
            </div>
        </#if>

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

        <#if item.attachmentUrl?has_content>
            <div class="files">
                <a class="file" href="/materials/${item.id}">
                    <span class="file__ext">PDF</span>
                    <span><b>Скачать материал</b><small>${item.title}</small></span>
                </a>
            </div>
        </#if>

        <footer class="lesson-footer">
            <#if canComplete>
                <#if completedIds?seq_contains(item.id)>
                    <span class="lesson-done">✓ Урок завершён</span>
                <#else>
                    <form method="post" action="/learn/${structure.course.id}/lessons/${item.id}/complete">
                        <#if _csrf??>
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                        </#if>
                        <button type="submit" class="btn btn--primary">Завершить урок</button>
                    </form>
                </#if>
            </#if>

            <#if nextItem??>
                <a href="/learn/${structure.course.id}/lessons/${nextItem.id}" class="btn btn-secondary lesson-next-btn">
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
</body>
</html>

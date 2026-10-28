<#import "macros/lesson.ftlh" as ln>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${item.title} · Brain Ecology</title>
    <link rel="stylesheet" href="/css/style.css">
    <link rel="stylesheet" href="/css/lesson-feedback.css">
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

        <#if item.itemType == "PRACTICE" && canComplete>
            <section class="practice">
                <h2 class="practice__title">Ваш ответ</h2>

                <#if practiceSent??>
                    <div class="alert alert--success">Ответ отправлен куратору</div>
                </#if>
                <#if practiceError??>
                    <div class="alert alert--error">${practiceError}</div>
                </#if>

                <#if submission??>
                    <#assign statusName = submission.status.name()>
                    <div class="practice__answer">
                        <div class="practice__status practice__status--${statusName?lower_case}">
                            <#if statusName == "SUBMITTED">На проверке
                            <#elseif statusName == "REVISION_NEEDED">На доработку
                            <#elseif statusName == "APPROVED">Принято
                            <#else>${statusName}
                            </#if>
                        </div>
                        <p class="practice__text">${submission.studentAnswer}</p>
                        <#if submission.curatorFeedback?has_content>
                            <div class="practice__feedback">
                                <b>Комментарий куратора:</b>
                                <p>${submission.curatorFeedback}</p>
                            </div>
                        </#if>
                    </div>
                </#if>

                <#if !(submission??) || submission.status.name() != "APPROVED">
                    <form method="post" action="/learn/${structure.course.id}/lessons/${item.id}/practice" class="practice__form">
                        <#if _csrf??>
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                        </#if>
                        <textarea class="input" name="answer" rows="6" required
                                  placeholder="Напишите ответ на задание">${(submission.studentAnswer)!''}</textarea>
                        <button type="submit" class="btn btn--primary">
                            <#if submission??>Отправить новый ответ<#else>Отправить ответ</#if>
                        </button>
                    </form>
                </#if>
            </section>
        </#if>

        <#if item.attachmentUrl?has_content>
            <div class="files">
                <a class="file" href="/materials/${item.id}">
                    <span class="file__ext">PDF</span>
                    <span><b>Скачать материал</b><small>${item.title}</small></span>
                </a>
            </div>
        </#if>

        <#if canComplete>
            <section class="ask-curator">
                <#if questionSent??>
                    <div class="alert alert--success">Вопрос отправлен, ответ придёт в раздел «Сообщения»</div>
                </#if>
                <#if questionError??>
                    <div class="alert alert--error">${questionError}</div>
                </#if>

                <details class="ask-curator__box"<#if questionError??> open</#if>>
                    <summary class="btn btn-secondary sm">Задать вопрос куратору</summary>
                    <form method="post" action="/learn/${structure.course.id}/lessons/${item.id}/question" class="ask-curator__form">
                        <#if _csrf??>
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                        </#if>
                        <textarea class="input" name="text" rows="4" required
                                  placeholder="Что непонятно в этом уроке?"></textarea>
                        <button type="submit" class="btn btn--primary">Отправить вопрос</button>
                    </form>
                </details>
            </section>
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

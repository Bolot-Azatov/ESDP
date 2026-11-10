<#import "macros/lesson.ftlh" as ln>
<#import "macros/cabinet.ftlh" as c>
<!DOCTYPE html>
<html lang="${c.lang()}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${itemText.title} · Brain Ecology</title>
    <link rel="stylesheet" href="/css/style.css">
    <link rel="stylesheet" href="/css/lesson-feedback.css">
    <link rel="stylesheet" href="/css/content.css">
    <link rel="stylesheet" href="/css/diagnostic.css">
</head>
<body>
<input type="checkbox" id="toc-check" class="toc-check">

<header class="lesson-bar">
    <div class="lesson-bar__inner">
        <a class="lesson-bar__back" href="/cabinet">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M19 12H5M11 6l-6 6 6 6"/></svg>
            ${c.t("lesson.back")}
        </a>
        <span class="lesson-bar__sep" aria-hidden="true"></span>
        <span class="lesson-bar__title">${tx.courseTitle}</span>
        <div class="lesson-bar__progress">
            <div class="bar"><i style="width:${progressPercent}%"></i></div>
            <span>${progressPercent}%</span>
        </div>
        <@c.langSwitch/>
        <label for="toc-check" class="btn btn-secondary sm toc-toggle">${c.t("lesson.program")}</label>
    </div>
</header>

<div class="learn lesson-layout">
    <aside class="lesson-sidebar card">
        <div class="toc__label">${c.t("lesson.modules", structure.modules?size)}</div>
        <@ln.lessonNav structure=structure currentItem=item completedIds=completedIds tx=tx/>
    </aside>

    <main class="lesson lesson-main card">
        <header class="lesson-header">
            <span class="eyebrow">${c.t("lesson.module", module.number, moduleText.title)}</span>
            <h1 class="h2">${itemText.title}</h1>
        </header>

        <#if !itemText.translated>
            <div class="lesson-lang-note">${c.t("lesson.notTranslated")}</div>
        </#if>

        <#if moduleText.goal?has_content>
            <div class="goal">
                <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="12" cy="12" r="9"/><circle cx="12" cy="12" r="4"/></svg>
                <span><b>${c.t("lesson.goal")}</b> ${moduleText.goal}</span>
            </div>
        </#if>

        <#if itemText.videoUrl?has_content>
            <div class="lesson-video">
                <iframe src="${itemText.videoUrl}" allowfullscreen></iframe>
            </div>
        </#if>

        <#if contentHtml?has_content && !(diagnostic??)>
            <div class="lesson-text content">
                ${contentHtml?no_esc}
            </div>
        </#if>

        <#if item.itemType == "PRACTICE" && canComplete>
            <section class="practice">
                <h2 class="practice__title">${c.t("lesson.practice.title")}</h2>

                <#if practiceSent??>
                    <div class="alert alert--success">${c.t("lesson.practice.sent")}</div>
                </#if>
                <#if practiceError??>
                    <div class="alert alert--error">${practiceError}</div>
                </#if>

                <#if submission??>
                    <#assign statusName = submission.status.name()>
                    <div class="practice__answer">
                        <div class="practice__status practice__status--${statusName?lower_case}">
                            ${c.t("lesson.practice.status." + statusName)}
                        </div>
                        <p class="practice__text">${submission.studentAnswer}</p>
                        <#if submission.curatorFeedback?has_content>
                            <div class="practice__feedback">
                                <b>${c.t("lesson.practice.comment")}</b>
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
                                  placeholder="${c.t("lesson.practice.placeholder")}">${(submission.studentAnswer)!''}</textarea>
                        <button type="submit" class="btn btn--primary">
                            <#if submission??>${c.t("lesson.practice.resend")}<#else>${c.t("lesson.practice.send")}</#if>
                        </button>
                    </form>
                </#if>
            </section>
        </#if>

        <#if item.itemType == "NEURO_RITUAL" && ritual??>
            <section class="practice" style="border-left: 4px solid var(--moss);">
                <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 8px; margin-bottom: 12px;">
                    <span class="practice__status" style="background: var(--mint); color: var(--moss);">
                        ${c.t("lesson.ritual.badge")}
                    </span>
                    <span style="font-size: 14px; font-weight: 600; color: var(--mut);">
                        ${c.t("lesson.ritual.frequency", ritual.targetFrequencyPerWeek?c)}
                    </span>
                </div>

                <h2 class="practice__title" style="margin-bottom: 8px;">${ritual.title}</h2>

                <#if ritual.instructions?has_content>
                    <div style="margin: 12px 0 16px; font-size: 15px; line-height: 1.6; white-space: pre-line; background: var(--w); border: 1px solid var(--line); padding: 14px; border-radius: 8px;">
                        ${ritual.instructions}
                    </div>
                </#if>

                <#if canComplete>
                    <div style="margin-top: 16px;">
                        <#if ritualDoneToday>
                            <span class="btn btn-secondary sm" style="cursor: default; opacity: 0.9; color: var(--moss); border-color: var(--moss);">
                                ✓ ${c.t("lesson.ritual.doneToday")}
                            </span>
                        <#else>
                            <form method="post" action="/learn/${structure.course.id?c}/rituals/${ritual.id?c}/done" style="margin: 0;">
                                <#if _csrf??>
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                </#if>
                                <button type="submit" class="btn btn--primary">
                                    ${c.t("lesson.ritual.markDone")}
                                </button>
                            </form>
                        </#if>
                    </div>
                </#if>
            </section>
        </#if>

        <#if diagnostic??>
            <#include "lesson/_diagnostic.ftlh">
        </#if>

        <#if itemText.attachmentUrl?has_content>
            <div class="files">
                <a class="file" href="/materials/${item.id?c}">
                    <span class="file__ext">PDF</span>
                    <span><b>${c.t("lesson.material")}</b><small>${itemText.title}</small></span>
                </a>
            </div>
        </#if>

        <#if canComplete>
            <section class="ask-curator">
                <#if questionSent??>
                    <div class="alert alert--success">${c.t("lesson.question.sent")}</div>
                </#if>
                <#if questionError??>
                    <div class="alert alert--error">${questionError}</div>
                </#if>

                <details class="ask-curator__box"<#if questionError??> open</#if>>
                    <summary class="btn btn-secondary sm">${c.t("lesson.question.ask")}</summary>
                    <form method="post" action="/learn/${structure.course.id}/lessons/${item.id}/question" class="ask-curator__form">
                        <#if _csrf??>
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                        </#if>
                        <textarea class="input" name="text" rows="4" required
                                  placeholder="${c.t("lesson.question.placeholder")}"></textarea>
                        <button type="submit" class="btn btn--primary">${c.t("lesson.question.send")}</button>
                    </form>
                </details>
            </section>
        </#if>

        <footer class="lesson-footer">
            <#if canComplete>
                <#if completedIds?seq_contains(item.id)>
                    <span class="lesson-done">${c.t("lesson.done")}</span>
                <#elseif !(diagnostic??) || !diagnostic.questions?has_content>
                    <form method="post" action="/learn/${structure.course.id}/lessons/${item.id}/complete">
                        <#if _csrf??>
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                        </#if>
                        <button type="submit" class="btn btn--primary">${c.t("lesson.complete")}</button>
                    </form>
                </#if>
            </#if>

            <#if nextItem??>
                <a href="/learn/${structure.course.id}/lessons/${nextItem.id}" class="btn btn-secondary lesson-next-btn">
                    ${c.t("lesson.next")}
                </a>
            <#else>
                <div class="lesson-completed-box">
                    <span class="lesson-completed-msg">${c.t("lesson.allDone")}</span>
                    <a href="/cabinet" class="btn btn-secondary sm">${c.t("lesson.toCabinet")}</a>
                </div>
            </#if>
        </footer>
    </main>
</div>
</body>
</html>

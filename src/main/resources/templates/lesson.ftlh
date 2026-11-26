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
    <link rel="stylesheet" href="/css/quiz.css">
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
                <iframe id="lesson-video-player"
                        src="${itemText.videoUrl}"
                        data-position-url="/learn/${structure.course.id?c}/lessons/${item.id?c}/position"
                        data-position-seconds="${(videoPositionSeconds!0)?c}"
                        <#if _csrf??>
                            data-csrf-name="${_csrf.parameterName}"
                            data-csrf-token="${_csrf.token}"
                        </#if>
                        allow="autoplay; encrypted-media; picture-in-picture"
                        allowfullscreen></iframe>
            </div>
            <script src="/js/video-position.js" defer></script>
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
                    <div class="content" style="margin: 12px 0 16px; font-size: 15px; line-height: 1.6; background: var(--w); border: 1px solid var(--line); padding: 14px; border-radius: 8px;">
                        <#if (ritualInstructionsHtml!'')?has_content>
                            ${ritualInstructionsHtml?no_esc}
                        <#else>
                            ${ritual.instructions}
                        </#if>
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

        <#if item.itemType == "NEURO_TRAINING">
            <style>
                .schulte-wrap {
                    display: flex;
                    flex-direction: column;
                    gap: 16px;
                    padding: 20px;
                    border: 1px solid var(--line);
                    border-radius: 14px;
                    background: var(--bg);
                }
                .schulte-results {
                    display: flex;
                    flex-wrap: wrap;
                    gap: 12px;
                }
                .schulte-badge {
                    background: var(--w);
                    border: 1px solid var(--line);
                    border-radius: 10px;
                    padding: 10px 14px;
                    font-size: 14px;
                }
                .schulte-badge b {
                    color: var(--moss);
                    font-size: 16px;
                }
                .schulte-grid {
                    display: grid;
                    grid-template-columns: repeat(5, 1fr);
                    gap: 6px;
                    width: 100%;
                    max-width: 360px;
                    aspect-ratio: 1;
                    margin: 0 auto;
                }
                .schulte-cell {
                    width: 100%;
                    height: 100%;
                    aspect-ratio: 1;
                    border-radius: 8px;
                    border: 1px solid var(--line);
                    background: var(--w);
                    font-size: clamp(16px, 4vw, 22px);
                    font-weight: 700;
                    color: var(--ink);
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    cursor: pointer;
                    user-select: none;
                    transition: background 0.15s, border-color 0.15s;
                    padding: 0;
                }
                .schulte-cell:hover {
                    border-color: var(--moss);
                }
                .schulte-cell.is-correct {
                    background: var(--mint);
                    color: var(--moss);
                    border-color: var(--moss);
                    cursor: default;
                }
                .schulte-cell.is-wrong {
                    background: #FBE1DD;
                    border-color: #C0392B;
                    color: #A3271A;
                }
                .schulte-board-meta {
                    display: flex;
                    justify-content: space-around;
                    align-items: center;
                    background: var(--w);
                    border: 1px solid var(--line);
                    border-radius: 10px;
                    padding: 10px 16px;
                    font-size: 14px;
                    font-weight: 600;
                }
            </style>

            <section class="schulte-wrap">
                <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 8px;">
                    <span class="practice__status" style="background: var(--mint); color: var(--moss);">
                        ${c.t("lesson.schulte.badge")}
                    </span>
                </div>

                <h2 style="margin: 0; font-size: 18px;">${c.t("lesson.schulte.title")}</h2>
                <p style="margin: 0; color: var(--mut); font-size: 14px;">${c.t("lesson.schulte.instructions")}</p>

                <!-- Отображение последнего и лучшего результатов -->
                <#if trainingLast?? || trainingBest??>
                    <div class="schulte-results">
                        <#if trainingLast??>
                            <div class="schulte-badge">
                                <span class="muted" style="display: block; font-size: 12px;">${c.t("lesson.schulte.lastResult")}</span>
                                <b>${(trainingLast.reactionTimeMs / 1000)?string["0.0"]} ${c.t("lesson.schulte.seconds")}</b>
                                <span style="font-size: 13px; color: var(--mut);">(${trainingLast.accuracyPercentage?string["0.0"]}%)</span>
                            </div>
                        </#if>
                        <#if trainingBest??>
                            <div class="schulte-badge" style="border-color: var(--moss);">
                                <span class="muted" style="display: block; font-size: 12px;">★ ${c.t("lesson.schulte.bestResult")}</span>
                                <b>${(trainingBest.reactionTimeMs / 1000)?string["0.0"]} ${c.t("lesson.schulte.seconds")}</b>
                                <span style="font-size: 13px; color: var(--mut);">(${trainingBest.accuracyPercentage?string["0.0"]}%)</span>
                            </div>
                        </#if>
                    </div>
                </#if>

                <!-- Кнопки управления -->
                <div style="display: flex; gap: 10px;">
                    <button type="button" id="schulte-start-btn" class="btn btn--primary">
                        <#if trainingLast??>${c.t("lesson.schulte.restart")}<#else>${c.t("lesson.schulte.start")}</#if>
                    </button>
                    <button type="button" id="schulte-reset-btn" class="btn btn-secondary" style="display: none;">
                        ${c.t("lesson.schulte.cancel")}
                    </button>
                </div>

                <!-- Поле игры -->
                <div id="schulte-board" style="display: none; flex-direction: column; gap: 14px;">
                    <div class="schulte-board-meta">
                        <div>${c.t("lesson.schulte.nextNumber")}: <span id="schulte-target" style="color: var(--moss); font-size: 18px;">1</span></div>
                        <div>${c.t("lesson.schulte.timer")}: <span id="schulte-timer" style="color: var(--ink);">0.0 с</span></div>
                        <div>${c.t("lesson.schulte.mistakes")}: <span id="schulte-mistakes-text" style="color: #C0392B;">0</span></div>
                    </div>
                    <div id="schulte-grid" class="schulte-grid"></div>
                </div>

                <!-- Невидимая форма для отправки результата -->
                <form id="schulte-form" method="post" action="/learn/${structure.course.id?c}/lessons/${item.id?c}/training" style="display: none;">
                    <#if _csrf??>
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                    </#if>
                    <input type="hidden" name="timeMs" id="schulte-time-ms">
                    <input type="hidden" name="mistakes" id="schulte-mistakes">
                </form>
            </section>
            <script src="/js/schulte.js"></script>
        </#if>

        <#if diagnostic??>
            <#include "lesson/_diagnostic.ftlh">
        </#if>

        <#if quiz?? && quiz.questions?has_content>
            <#include "lesson/_quiz.ftlh">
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
                <#elseif (!(diagnostic??) || !diagnostic.questions?has_content) && (!(quiz??) || !quiz.questions?has_content)>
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

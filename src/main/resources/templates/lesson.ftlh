<#import "macros/lesson.ftlh" as ln>
<#import "macros/cabinet.ftlh" as c>
<#assign practiceTag = {"SUBMITTED": "tag--blue", "REVISION_NEEDED": "tag--warning", "APPROVED": "tag--success"}>
<!DOCTYPE html>
<html lang="${c.lang()}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${itemText.title} · Brain Ecology</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Manrope:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-QWTKZyjpPEjISv5WaRU9OFeRpok6YctnYmDr5pNlyT2bRjXh0JMhjY6hW+ALEwIH" crossorigin="anonymous">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet" integrity="sha384-XGjxtQfXaH2tnPFa9x+ruJTuLE3Aa6LhHSWRr1XeTyhezb4abCG4ccI5AkVDxqC+" crossorigin="anonymous">
    <link href="/css/redesign/site.css" rel="stylesheet">
    <link href="/css/redesign/cabinet.css" rel="stylesheet">
    <link rel="stylesheet" href="/css/content.css">
    <link rel="stylesheet" href="/css/diagnostic.css">
    <link rel="stylesheet" href="/css/quiz.css">
    <style>
        body.lesson-body {
            --line: var(--be-gray-200);
            --moss: var(--be-blue-600);
            --mint: var(--be-blue-50);
            --amber: var(--be-blue-700);
            --w: #fff;
            --bg: var(--be-gray-100);
            --ink: var(--be-gray-900);
            --mut: var(--be-gray-500);
        }
        .lesson-video iframe {
            position: absolute;
            inset: 0;
            width: 100%;
            height: 100%;
            border: 0;
        }
    </style>
</head>
<body class="lesson-body">

<header class="lesson-bar">
    <a href="/cabinet" class="lesson-bar__back"><i class="bi bi-arrow-left"></i> <span>${c.t("lesson.back")}</span></a>
    <span class="text-secondary d-none d-lg-inline">|</span>
    <span class="lesson-bar__course">${tx.courseTitle}</span>
    <div class="lesson-bar__progress">
        <div class="be-progress be-progress--sm"><span class="be-progress__fill" data-progress="${progressPercent?c}" style="width:0"></span></div>
        ${progressPercent}%
    </div>
    <nav class="lang-switch" aria-label="${c.t("cabinet.lang.aria")}">
        <#list {"ky": "КЫР", "ru": "РУС", "en": "ENG"} as code, label>
            <a href="?lang=${code}" data-lang="${code}"<#if c.lang() == code> class="active" aria-current="true"</#if>>${label}</a>
        </#list>
    </nav>
    <button class="btn btn-sm btn-outline-primary d-lg-none" type="button" data-bs-toggle="offcanvas" data-bs-target="#lessonToc" aria-controls="lessonToc">
        <i class="bi bi-list-ul me-1"></i> ${c.t("lesson.program")}
    </button>
</header>

<div class="lesson">
    <aside class="lesson-toc offcanvas-lg offcanvas-start" tabindex="-1" id="lessonToc" aria-label="${c.t("lesson.program")}">
        <div class="offcanvas-header d-lg-none">
            <b>${c.t("lesson.program")}</b>
            <button type="button" class="btn-close" data-bs-dismiss="offcanvas" data-bs-target="#lessonToc" aria-label="${c.t("cabinet.menu.close")}"></button>
        </div>
        <div class="offcanvas-body d-block">
            <div class="lesson-toc__label">${c.t("lesson.modules", structure.modules?size)}</div>
            <@ln.lessonNav structure=structure currentItem=item completedIds=completedIds tx=tx doneModules=doneModules/>
        </div>
    </aside>

    <main class="lesson-main">
        <article class="lesson-card">
            <span class="eyebrow mb-1">${c.t("lesson.module", module.number, moduleText.title)}</span>
            <h1>${itemText.title}</h1>

            <#if !itemText.translated>
                <div class="be-alert be-alert--warning mb-3"><i class="bi bi-translate"></i><span>${c.t("lesson.notTranslated")}</span></div>
            </#if>

            <#if moduleText.goal?has_content>
                <div class="lesson-goal"><i class="bi bi-bullseye"></i><div><b>${c.t("lesson.goal")}</b> ${moduleText.goal}</div></div>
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
                <div class="lesson-text content" data-zoomable>
                    ${contentHtml?no_esc}
                </div>
            </#if>

            <#if item.itemType == "PRACTICE" && canComplete>
                <section class="lesson-block">
                    <h2 class="h5">${c.t("lesson.practice.title")}</h2>

                    <#if practiceSent??>
                        <div class="be-alert be-alert--success mb-3"><i class="bi bi-send-check"></i><span>${c.t("lesson.practice.sent")}</span></div>
                    </#if>
                    <#if practiceError??>
                        <div class="be-alert be-alert--error mb-3"><i class="bi bi-exclamation-circle"></i><span>${practiceError}</span></div>
                    </#if>

                    <#if submission??>
                        <#assign statusName = submission.status.name()>
                        <div class="panel panel--soft mb-3">
                            <div class="d-flex justify-content-between flex-wrap gap-2 mb-2">
                                <small class="text-secondary fw-bold">${c.t("cabinet.practices.myAnswer")}</small>
                                <span class="tag ${practiceTag[statusName]!""}">${c.t("lesson.practice.status." + statusName)}</span>
                            </div>
                            <p class="mb-0" style="white-space: pre-line">${submission.studentAnswer}</p>
                            <#if submission.curatorFeedback?has_content>
                                <div class="mt-3">
                                    <small class="fw-bold d-block">${c.t("lesson.practice.comment")}</small>
                                    ${submission.curatorFeedback}
                                </div>
                            </#if>
                        </div>
                    </#if>

                    <#if !(submission??) || submission.status.name() != "APPROVED">
                        <form method="post" action="/learn/${structure.course.id}/lessons/${item.id}/practice">
                            <#if _csrf??>
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                            </#if>
                            <div class="form-floating mb-3">
                                <textarea class="form-control" id="answer" name="answer" placeholder="x" style="height:140px" required>${(submission.studentAnswer)!''}</textarea>
                                <label for="answer">${c.t("lesson.practice.placeholder")}</label>
                            </div>
                            <button type="submit" class="btn btn-primary">
                                <i class="bi bi-send me-1"></i>
                                <#if submission??>${c.t("lesson.practice.resend")}<#else>${c.t("lesson.practice.send")}</#if>
                            </button>
                        </form>
                    </#if>
                </section>
            </#if>

            <#if item.itemType == "NEURO_RITUAL" && ritual??>
                <section class="lesson-block lesson-block--ritual">
                    <div class="d-flex flex-wrap gap-2 mb-2">
                        <span class="tag tag--blue"><i class="bi bi-clock-history"></i> ${c.t("lesson.ritual.badge")}</span>
                        <span class="tag">${c.t("lesson.ritual.frequency", ritual.targetFrequencyPerWeek?c)}</span>
                    </div>
                    <h2 class="h4">${ritual.title}</h2>

                    <#if ritual.instructions?has_content>
                        <div class="ritual-card__instr content mb-3" data-zoomable<#if (ritualInstructionsHtml!'')?has_content> style="white-space: normal"</#if>>
                            <#if (ritualInstructionsHtml!'')?has_content>${ritualInstructionsHtml?no_esc}<#else>${ritual.instructions}</#if>
                        </div>
                    </#if>

                    <#if canComplete>
                        <#if ritualDoneToday>
                            <span class="tag tag--success"><i class="bi bi-check2-circle"></i> ${c.t("lesson.ritual.doneToday")}</span>
                        <#else>
                            <form method="post" action="/learn/${structure.course.id?c}/rituals/${ritual.id?c}/done" class="m-0" data-single-submit>
                                <#if _csrf??>
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                </#if>
                                <button type="submit" class="btn btn-primary"><i class="bi bi-check2-circle me-1"></i> ${c.t("lesson.ritual.markDone")}</button>
                            </form>
                        </#if>
                    </#if>
                </section>
            </#if>

            <#if item.itemType == "NEURO_TRAINING">
                <section class="lesson-block text-center">
                    <span class="tag tag--blue mb-2"><i class="bi bi-grid-3x3"></i> ${c.t("lesson.schulte.badge")}</span>
                    <h2 class="h4">${c.t("lesson.schulte.title")}</h2>
                    <p class="text-secondary mx-auto" style="max-width:520px">${c.t("lesson.schulte.instructions")}</p>

                    <#if trainingLast?? || trainingBest??>
                        <div class="d-flex justify-content-center flex-wrap gap-2 mb-3">
                            <#if trainingLast??>
                                <span class="tag">${c.t("lesson.schulte.lastResult")}: ${(trainingLast.reactionTimeMs / 1000)?string["0.0"]} ${c.t("lesson.schulte.seconds")} (${trainingLast.accuracyPercentage?string["0.0"]}%)</span>
                            </#if>
                            <#if trainingBest??>
                                <span class="tag tag--blue"><i class="bi bi-star-fill"></i> ${c.t("lesson.schulte.bestResult")}: ${(trainingBest.reactionTimeMs / 1000)?string["0.0"]} ${c.t("lesson.schulte.seconds")} (${trainingBest.accuracyPercentage?string["0.0"]}%)</span>
                            </#if>
                        </div>
                    </#if>

                    <div id="schulte-board" style="display: none; flex-direction: column; gap: 14px;">
                        <div class="schulte-meta">
                            <span>${c.t("lesson.schulte.nextNumber")}: <b id="schulte-target">1</b></span>
                            <span>${c.t("lesson.schulte.timer")}: <b id="schulte-timer" data-seconds-label="${c.t("lesson.schulte.seconds")?html}">0.0 ${c.t("lesson.schulte.seconds")}</b></span>
                            <span>${c.t("lesson.schulte.mistakes")}: <b id="schulte-mistakes-text">0</b></span>
                        </div>
                        <div id="schulte-grid" class="schulte" aria-label="${c.t("lesson.schulte.title")}"></div>
                    </div>

                    <div class="d-flex justify-content-center gap-2 mt-3">
                        <button type="button" id="schulte-start-btn" class="btn btn-primary">
                            <i class="bi bi-play-fill me-1"></i>
                            <#if trainingLast??>${c.t("lesson.schulte.restart")}<#else>${c.t("lesson.schulte.start")}</#if>
                        </button>
                        <button type="button" id="schulte-reset-btn" class="btn btn-outline-primary" style="display: none;">
                            ${c.t("lesson.schulte.cancel")}
                        </button>
                    </div>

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
                <a href="/materials/${item.id?c}" class="lesson-file">
                    <div class="file-icon"><i class="bi bi-file-earmark-text"></i><span>PDF</span></div>
                    <div><b class="d-block">${c.t("lesson.material")}</b><small class="text-secondary">${itemText.title}</small></div>
                    <i class="bi bi-download ms-auto text-primary fs-5"></i>
                </a>
            </#if>

            <#if canComplete>
                <#if questionSent??>
                    <div class="be-alert be-alert--success mt-4"><i class="bi bi-send-check"></i><span>${c.t("lesson.question.sent")}</span></div>
                </#if>
                <#if questionError??>
                    <div class="be-alert be-alert--error mt-4"><i class="bi bi-exclamation-circle"></i><span>${questionError}</span></div>
                </#if>

                <details class="ask-curator mt-4 pt-3 border-top"<#if questionError??> open</#if>>
                    <summary><i class="bi bi-chat-dots"></i> ${c.t("lesson.question.ask")} <i class="bi bi-chevron-down"></i></summary>
                    <form method="post" action="/learn/${structure.course.id}/lessons/${item.id}/question" class="mt-3">
                        <#if _csrf??>
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                        </#if>
                        <div class="form-floating mb-2">
                            <textarea class="form-control" id="question" name="text" placeholder="x" style="height:110px" required></textarea>
                            <label for="question">${c.t("lesson.question.placeholder")}</label>
                        </div>
                        <button type="submit" class="btn btn-primary btn-sm">${c.t("lesson.question.send")}</button>
                    </form>
                </details>
            </#if>

            <div class="lesson-foot">
                <div>
                    <#if canComplete>
                        <#if completedIds?seq_contains(item.id)>
                            <span class="tag tag--success">${c.t("lesson.done")}</span>
                        <#elseif item.itemType.name() == "PRACTICE" && !(submission?? && submission.status.name() == "APPROVED")>
                            <span class="text-muted small">${c.t("lesson.practice.completeHint")}</span>
                        <#elseif item.itemType.name() == "NEURO_TRAINING" || (item.itemType.name() == "NEURO_RITUAL" && ritual??)>
                        <#elseif (!(diagnostic??) || !diagnostic.questions?has_content) && (!(quiz??) || !quiz.questions?has_content)>
                            <form method="post" action="/learn/${structure.course.id}/lessons/${item.id}/complete" class="m-0">
                                <#if _csrf??>
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                </#if>
                                <button type="submit" class="btn btn-outline-primary"><i class="bi bi-check2 me-1"></i> ${c.t("lesson.complete")}</button>
                            </form>
                        </#if>
                    </#if>
                </div>

                <#if nextItem??>
                    <a href="/learn/${structure.course.id}/lessons/${nextItem.id}" class="btn btn-primary">
                        ${c.t("lesson.next")}
                    </a>
                </#if>
            </div>

            <#if !(nextItem??)>
                <div class="all-done mt-4">
                    <p class="fw-bold fs-5 mb-3">${c.t("lesson.allDone")}</p>
                    <a href="/cabinet" class="btn btn-primary">${c.t("lesson.toCabinet")}</a>
                </div>
            </#if>
        </article>
    </main>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js" integrity="sha384-YvpcrYf0tY3lHB60NNkmXc5s9fDVZLESaAA55NDzOxhy9GkcIdslK1eN7N6jIeHz" crossorigin="anonymous"></script>
<script src="/js/redesign/common.js"></script>
<script src="/js/redesign/cabinet.js"></script>
</body>
</html>
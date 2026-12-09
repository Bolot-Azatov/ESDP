<section class="quiz">
    <#if quizError??>
        <div class="be-alert be-alert--error mb-3"><i class="bi bi-exclamation-circle"></i><span>${quizError}</span></div>
    </#if>

    <#assign result = quiz.lastResult!>
    <#assign showForm = canComplete && quiz.canAttempt && !quiz.passed && (!result?has_content || !result.passed || retake)>

    <#if result?has_content && (!retake || !quiz.canAttempt)>
        <div class="quiz__result quiz__result--<#if result.passed>passed<#else>failed</#if>">
            <h2 class="quiz__title">${c.t("quiz.result.title")}</h2>
            <p class="quiz__score">${c.t("quiz.result.score", result.scorePercent)}</p>
            <p class="quiz__verdict">
                <#if quiz.passed || result.passed>${c.t("quiz.result.passed")}<#else>${c.t("quiz.result.failed")}</#if>
            </p>
            <#if quiz.passed>
                <p class="quiz__intro">${c.t("quiz.result.final")}</p>
            </#if>
            <#if quiz.passed && quiz.correctAnswers?has_content>
                <div class="quiz__review">
                    <h3 class="quiz__title">${c.t("quiz.review.title")}</h3>
                    <#list quiz.correctAnswers as answer>
                        <div class="quiz__review-item">
                            <strong>${answer.questionText}</strong>
                            <p>${c.t("quiz.review.correct", answer.correctOptionText)}</p>
                        </div>
                    </#list>
                </div>
            </#if>
            <#if canComplete && quiz.canAttempt && !quiz.passed && !retake>
                <a href="/learn/${structure.course.id?c}/lessons/${item.id?c}?retake=true" class="btn btn-sm btn-outline-primary"><i class="bi bi-arrow-repeat me-1"></i> ${c.t("quiz.retake")}</a>
            </#if>
        </div>
    </#if>

    <#if canComplete && !quiz.canAttempt && !quiz.passed>
        <div class="be-alert be-alert--error mb-3" role="status">
            <i class="bi bi-clock-history"></i>
            <span><#if quiz.dailyLimitReached>${c.t("quiz.limit.daily", quiz.minutesUntilNextAttempt)}<#else>${c.t("quiz.limit.wait", quiz.minutesUntilNextAttempt)}</#if></span>
        </div>
    </#if>

    <#if showForm>
        <form method="post" action="/learn/${structure.course.id?c}/lessons/${item.id?c}/quiz" class="quiz__form">
            <#if _csrf??>
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            </#if>
            <p class="quiz__intro">${c.t("quiz.intro")}</p>
            <p class="quiz__intro">${c.t("quiz.limit.remaining", quiz.attemptsRemaining)}</p>

            <#list quiz.questions as question>
                <fieldset class="quiz__question" data-message="${c.t("quiz.required", question.number)}">
                    <legend><span class="quiz__number">${question.number}.</span> ${question.text}</legend>
                    <div class="quiz__options">
                        <#list question.options as option>
                            <label class="quiz__option">
                                <input type="radio" name="q${question.id?c}" value="${option.id?c}" required>
                                <span>${option.text}</span>
                            </label>
                        </#list>
                    </div>
                </fieldset>
            </#list>

            <div class="quiz__actions">
                <button type="submit" class="btn btn-primary">${c.t("quiz.submit")}</button>
                <#if retake && result?has_content>
                    <a href="/learn/${structure.course.id?c}/lessons/${item.id?c}" class="btn btn-outline-primary">${c.t("quiz.cancel")}</a>
                </#if>
            </div>
        </form>
        <script src="/js/diagnostic.js" defer></script>
    </#if>
</section>

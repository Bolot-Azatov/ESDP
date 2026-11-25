<section class="diagnostic">
    <#if diagnosticError??>
        <div class="be-alert be-alert--error mb-3"><i class="bi bi-exclamation-circle"></i><span>${diagnosticError}</span></div>
    </#if>

    <#if diagnostic.completed && !retake>
        <div class="diagnostic__result diagnostic__result--${diagnostic.level?lower_case}">
            <h2 class="diagnostic__title">${c.t("diagnostic.result.title")}</h2>
            <p class="diagnostic__score">${c.t("diagnostic.result.score", diagnostic.userScore, diagnostic.maxScore)}</p>
            <div class="diagnostic__level">
                <span class="diagnostic-level diagnostic-level--${diagnostic.level?lower_case}">${c.t("diagnostic.level." + diagnostic.level)}</span>
                <p>${c.t("diagnostic.level." + diagnostic.level + ".text")}</p>
            </div>
            <#if canComplete && diagnostic.questions?has_content>
                <a href="/learn/${structure.course.id}/lessons/${item.id}?retake=true" class="btn btn-sm btn-outline-primary"><i class="bi bi-arrow-repeat me-1"></i> ${c.t("diagnostic.retake")}</a>
            </#if>
        </div>
    <#elseif diagnostic.questions?has_content>
        <form method="post" action="/learn/${structure.course.id}/lessons/${item.id}/diagnostic" class="diagnostic__form">
            <#if _csrf??>
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            </#if>
            <p class="diagnostic__intro">${c.t("diagnostic.intro")}</p>

            <#list diagnostic.questions as question>
                <fieldset class="diagnostic__question" data-message="${c.t("diagnostic.required", question.number)}">
                    <legend><span class="diagnostic__number">${question.number}.</span> ${question.text}</legend>
                    <div class="diagnostic__options">
                        <#list question.options as option>
                            <label class="diagnostic__option">
                                <input type="radio" name="q${question.id?c}" value="${option.id?c}" required>
                                <span class="diagnostic__points">${option.score}</span>
                                <span>${option.text}</span>
                            </label>
                        </#list>
                    </div>
                </fieldset>
            </#list>

            <#if canComplete>
                <div class="diagnostic__actions">
                    <button type="submit" class="btn btn-primary">${c.t("diagnostic.submit")}</button>
                    <#if diagnostic.completed>
                        <a href="/learn/${structure.course.id}/lessons/${item.id}" class="btn btn-outline-primary">${c.t("diagnostic.cancel")}</a>
                    </#if>
                </div>
            </#if>
        </form>
        <script src="/js/diagnostic.js" defer></script>
    <#else>
        <p class="diagnostic__empty">${c.t("diagnostic.empty")}</p>
    </#if>
</section>
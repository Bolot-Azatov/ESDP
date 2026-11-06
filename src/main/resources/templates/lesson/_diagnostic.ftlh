<section class="diagnostic">
    <#if diagnosticError??>
        <div class="alert alert--error">${diagnosticError}</div>
    </#if>

    <#if diagnostic.questions?has_content>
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
                                <input type="radio" name="q${question.number?c}" value="${option.score?c}" required>
                                <span class="diagnostic__points">${option.score}</span>
                                <span>${option.label}</span>
                            </label>
                        </#list>
                    </div>
                </fieldset>
            </#list>

            <#if canComplete>
                <div class="diagnostic__actions">
                    <button type="submit" class="btn btn--primary">${c.t("diagnostic.submit")}</button>
                </div>
            </#if>
        </form>
        <script src="/js/diagnostic.js" defer></script>
    <#else>
        <p class="diagnostic__empty">${c.t("diagnostic.empty")}</p>
    </#if>
</section>

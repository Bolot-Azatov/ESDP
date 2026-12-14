<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>

<#assign pageTitle><@spring.message "auth.reset.title"/></#assign>

<@l.auth title=pageTitle status=true>

    <div class="status-icon"><span class="wiggle"><i class="bi bi-shield-lock"></i></span></div>

    <div>
        <h2><@spring.message "auth.reset.title"/></h2>
        <p class="auth-card__sub"><@spring.message "auth.reset.subtitle"/></p>
    </div>

    <form class="auth-form text-start" method="post" action="/reset-password" novalidate>
        <#if _csrf??>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        </#if>
        <input type="hidden" name="token" value="${(resetPasswordForm.token)!''}">

        <#if rateLimitMinutes??>
            <div class="auth-alert auth-alert--error mb-3" role="alert">
                <i class="bi bi-exclamation-circle"></i>
                <span>${springMacroRequestContext.getMessage("auth.rateLimit.exceeded", [rateLimitMinutes?c])}</span>
            </div>
        </#if>

        <@spring.bind "resetPasswordForm.password"/>
        <div class="mb-3">
            <div class="form-floating pw-field">
                <input type="password" class="form-control<#if spring.status.error> is-invalid</#if>" id="password" name="password"
                       placeholder="<@spring.message "auth.reset.passwordPlaceholder"/>" autocomplete="new-password"
                       data-pw-meter="pwMeter" required>
                <label for="password"><@spring.message "auth.reset.password"/></label>
                <@l.pwToggle id="password"/>
                <#if spring.status.error><div class="invalid-feedback">${spring.status.errorMessages?first}</div></#if>
            </div>
            <div class="pw-meter" id="pwMeter" data-level="0" aria-hidden="true"><span></span><span></span><span></span><span></span></div>
            <div class="pw-hint"><@spring.message "auth.reset.passwordPlaceholder"/></div>
        </div>

        <@spring.bind "resetPasswordForm.confirmPassword"/>
        <div class="form-floating pw-field mb-4">
            <input type="password" class="form-control<#if spring.status.error> is-invalid</#if>" id="confirmPassword" name="confirmPassword"
                   placeholder="<@spring.message "auth.reset.confirmPassword"/>" autocomplete="new-password" required>
            <label for="confirmPassword"><@spring.message "auth.reset.confirmPassword"/></label>
            <@l.pwToggle id="confirmPassword"/>
            <#if spring.status.error><div class="invalid-feedback">${spring.status.errorMessages?first}</div></#if>
        </div>

        <button type="submit" class="btn btn-primary w-100 btn-submit">
            <span class="spinner-border me-2" aria-hidden="true"></span>
            <span class="btn-submit__text"><@spring.message "auth.reset.submit"/></span>
        </button>
    </form>

    <a href="/login" class="back-link"><i class="bi bi-arrow-left"></i> <@spring.message "auth.forgot.back"/></a>

</@l.auth>

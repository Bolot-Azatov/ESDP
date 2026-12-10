<#import "/spring.ftl" as spring>
<#import "macros/captcha.ftlh" as cap>
<#import "layout.ftlh" as l>

<#assign pageTitle><@spring.message "auth.forgot.title"/></#assign>
<#assign hasEmailError = (emailError?? && emailError)>

<@l.auth title=pageTitle status=true>

    <div class="status-icon"><span class="wiggle"><i class="bi bi-key"></i></span></div>

    <div>
        <h2><@spring.message "auth.forgot.title"/></h2>
        <p class="auth-card__sub"><@spring.message "auth.forgot.description"/></p>
    </div>

    <form class="auth-form text-start" method="post" action="/forgot-password" novalidate>
        <#if _csrf??>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        </#if>

        <#if rateLimitMinutes??>
            <div class="auth-alert auth-alert--error mb-3" role="alert">
                <i class="bi bi-exclamation-circle"></i>
                <span>
            ${springMacroRequestContext.getMessage(
            "auth.rateLimit.exceeded",
            [rateLimitMinutes?c]
            )}
        </span>
            </div>
        </#if>

        <div class="form-floating mb-4">
            <input type="email" class="form-control<#if hasEmailError> is-invalid</#if>" id="email" name="email"
                   placeholder="name@example.com" autocomplete="email" required value="${email!''}">
            <label for="email"><@spring.message "auth.forgot.email"/></label>
            <#if hasEmailError><div class="invalid-feedback"><@spring.message "auth.forgot.email.required"/></div></#if>
        </div>

        <@cap.widget/>

        <button type="submit" class="btn btn-primary w-100 btn-submit">
            <span class="spinner-border me-2" aria-hidden="true"></span>
            <span class="btn-submit__text"><@spring.message "auth.forgot.submit"/></span>
        </button>
    </form>

    <a href="/login" class="back-link"><i class="bi bi-arrow-left"></i> <@spring.message "auth.forgot.back"/></a>

</@l.auth>

<#import "/spring.ftl" as spring>
<#import "macros/captcha.ftlh" as cap>
<#import "layout.ftlh" as l>

<#assign pageTitle><@spring.message "auth.register.title"/></#assign>

<@l.auth title=pageTitle tab="register">

    <div>
        <h2><@spring.message "auth.register.title"/></h2>
        <p class="auth-card__sub"><@spring.message "auth.register.subtitle"/></p>
    </div>

    <form class="auth-form" method="post" action="/register" novalidate>
        <#if _csrf??>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        </#if>

        <#if rateLimitMinutes??>
            <div class="auth-alert auth-alert--error mb-3" role="alert">
                <i class="bi bi-exclamation-circle"></i>
                <span>${springMacroRequestContext.getMessage("auth.rateLimit.exceeded", [rateLimitMinutes?c])}</span>
            </div>
        </#if>

        <div class="row g-3 mb-3">
            <div class="col-sm-6">
                <@spring.bind "registerForm.name"/>
                <div class="form-floating">
                    <input type="text" class="form-control<#if spring.status.error> is-invalid</#if>" id="name" name="name"
                           value="${(registerForm.name)!''}" placeholder="<@spring.message "auth.register.name"/>"
                           autocomplete="given-name" required>
                    <label for="name"><@spring.message "auth.register.name"/></label>
                    <#if spring.status.error><div class="invalid-feedback">${spring.status.errorMessages?first}</div></#if>
                </div>
            </div>
            <div class="col-sm-6">
                <@spring.bind "registerForm.lastName"/>
                <div class="form-floating">
                    <input type="text" class="form-control<#if spring.status.error> is-invalid</#if>" id="lastName" name="lastName"
                           value="${(registerForm.lastName)!''}" placeholder="<@spring.message "auth.register.lastName"/>"
                           autocomplete="family-name" required>
                    <label for="lastName"><@spring.message "auth.register.lastName"/></label>
                    <#if spring.status.error><div class="invalid-feedback">${spring.status.errorMessages?first}</div></#if>
                </div>
            </div>
        </div>

        <@spring.bind "registerForm.email"/>
        <div class="form-floating mb-3">
            <input type="email" class="form-control<#if spring.status.error> is-invalid</#if>" id="email" name="email"
                   value="${(registerForm.email)!''}" placeholder="name@example.com" autocomplete="email" required>
            <label for="email"><@spring.message "auth.register.email"/></label>
            <#if spring.status.error><div class="invalid-feedback">${spring.status.errorMessages?first}</div></#if>
        </div>

        <@spring.bind "registerForm.phone"/>
        <div class="form-floating mb-3">
            <input type="tel" class="form-control<#if spring.status.error> is-invalid</#if>" id="phone" name="phone"
                   value="${(registerForm.phone)!''}" placeholder="+996 555 123 456" autocomplete="tel" maxlength="30">
            <label for="phone"><@spring.message "auth.register.phone"/></label>
            <#if spring.status.error><div class="invalid-feedback">${spring.status.errorMessages?first}</div></#if>
        </div>

        <@spring.bind "registerForm.password"/>
        <div class="mb-3">
            <div class="form-floating pw-field">
                <input type="password" class="form-control<#if spring.status.error> is-invalid</#if>" id="password" name="password"
                       placeholder="<@spring.message "auth.register.passwordPlaceholder"/>" autocomplete="new-password"
                       data-pw-meter="pwMeter" required>
                <label for="password"><@spring.message "auth.register.password"/></label>
                <@l.pwToggle id="password"/>
                <#if spring.status.error><div class="invalid-feedback">${spring.status.errorMessages?first}</div></#if>
            </div>
            <div class="pw-meter" id="pwMeter" data-level="0" aria-hidden="true"><span></span><span></span><span></span><span></span></div>
            <div class="pw-hint"><@spring.message "auth.register.passwordPlaceholder"/></div>
        </div>

        <@spring.bind "registerForm.confirmPassword"/>
        <div class="form-floating pw-field mb-4">
            <input type="password" class="form-control<#if spring.status.error> is-invalid</#if>" id="confirmPassword" name="confirmPassword"
                   placeholder="<@spring.message "auth.register.confirmPassword"/>" autocomplete="new-password" required>
            <label for="confirmPassword"><@spring.message "auth.register.confirmPassword"/></label>
            <@l.pwToggle id="confirmPassword"/>
            <#if spring.status.error><div class="invalid-feedback">${spring.status.errorMessages?first}</div></#if>
        </div>

        <@spring.bind "registerForm.agreement"/>
        <div class="mb-4">
            <label class="agreement">
                <input class="form-check-input<#if spring.status.error> is-invalid</#if>" type="checkbox" id="agreement" name="agreement"
                       value="true"<#if (registerForm.agreement)!false> checked</#if>>
                <span>
                    <@spring.message "auth.register.agreementStart"/>
                    <a href="/legal/offer" target="_blank" rel="noopener"><@spring.message "auth.register.offer"/></a>,
                    <a href="/legal/privacy" target="_blank" rel="noopener"><@spring.message "auth.register.privacy"/></a>
                    <@spring.message "auth.register.agreementAnd"/>
                    <a href="/legal/personal-data" target="_blank" rel="noopener"><@spring.message "auth.register.personalData"/></a>
                </span>
            </label>
            <#if spring.status.error><div class="invalid-feedback d-block">${spring.status.errorMessages?first}</div></#if>
        </div>

        <@cap.widget/>

        <button type="submit" class="btn btn-primary w-100 btn-submit">
            <span class="spinner-border me-2" aria-hidden="true"></span>
            <span class="btn-submit__text"><@spring.message "auth.register.submit"/></span>
        </button>
    </form>

    <p class="auth-switch">
        <@spring.message "auth.register.haveAccount"/>
        <a href="/login" data-tab-link><@spring.message "auth.login.submit"/></a>
    </p>

</@l.auth>

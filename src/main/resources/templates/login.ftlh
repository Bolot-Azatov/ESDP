<#import "/spring.ftl" as spring>
<#import "macros/captcha.ftlh" as cap>
<#import "layout.ftlh" as l>

<#assign pageTitle><@spring.message "auth.login.title"/></#assign>

<@l.auth title=pageTitle tab="login">

    <div>
        <h2><@spring.message "auth.login.welcome"/></h2>
        <p class="auth-card__sub"><@spring.message "auth.login.subtitle"/></p>
    </div>

    <#if rateLimitMinutes??>
        <div class="auth-alert auth-alert--error" role="alert">
            <i class="bi bi-exclamation-circle"></i>
            <span>
                ${springMacroRequestContext.getMessage(
                "auth.rateLimit.exceeded",
                [rateLimitMinutes?c]
                )}
            </span>
        </div>
    </#if>

    <#if registered || reset || error>
        <div>
            <#if registered>
                <div class="auth-alert auth-alert--success">
                    <i class="bi bi-envelope-check"></i>
                    <span><@spring.message "auth.login.registered"/></span>
                </div>
            </#if>

            <#if reset>
                <div class="auth-alert auth-alert--success">
                    <i class="bi bi-shield-check"></i>
                    <span><@spring.message "auth.login.resetSuccess"/></span>
                </div>
            </#if>

            <#if error>
                <div class="auth-alert auth-alert--error" role="alert">
                    <i class="bi bi-exclamation-circle"></i>
                    <span><@spring.message "auth.login.error"/></span>
                </div>
            </#if>
        </div>
    </#if>

    <form class="auth-form" method="post" action="/login" novalidate>
        <#if _csrf??>
            <input type="hidden"
                   name="${_csrf.parameterName}"
                   value="${_csrf.token}"/>
        </#if>

        <div class="form-floating mb-3">
            <input type="email"
                   class="form-control<#if error> is-invalid</#if>"
                   id="email"
                   name="email"
                   value="${(loginEmail!"")?html}"
                   placeholder="name@example.com"
                   autocomplete="email"
                   required>
            <label for="email">
                <@spring.message "auth.login.email"/>
            </label>
        </div>

        <div class="form-floating pw-field mb-2">
            <input type="password"
                   class="form-control<#if error> is-invalid</#if>"
                   id="password"
                   name="password"
                   placeholder="<@spring.message "auth.login.passwordPlaceholder"/>"
                   autocomplete="current-password"
                   required>
            <label for="password">
                <@spring.message "auth.login.password"/>
            </label>
            <@l.pwToggle id="password"/>
        </div>

        <div class="text-end mb-4">
            <a href="/forgot-password" class="forgot-link">
                <@spring.message "auth.login.forgot"/>
            </a>
        </div>

        <@cap.widget/>

        <button type="submit" class="btn btn-primary w-100 btn-submit">
            <span class="spinner-border me-2" aria-hidden="true"></span>
            <span class="btn-submit__text">
                <@spring.message "auth.login.submit"/>
            </span>
        </button>
    </form>

    <p class="auth-switch">
        <@spring.message "auth.login.noAccount"/>
        <a href="/register" data-tab-link>
            <@spring.message "auth.login.registerLink"/>
        </a>
    </p>

</@l.auth>

<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>

<#assign pageTitle><@spring.message "auth.login.title"/></#assign>

<@l.auth title=pageTitle tab="login">

    <form class="tab-panel" method="post" action="/login">

        <#if _csrf??>
            <input type="hidden"
                   name="${_csrf.parameterName}"
                   value="${_csrf.token}"/>
        </#if>

        <h2>
            <@spring.message "auth.login.welcome"/>
        </h2>

        <#if registered>
            <div class="alert alert--success">
                <@spring.message "auth.login.registered"/>
            </div>
        </#if>

        <#if reset>
            <div class="alert alert--success">
                <@spring.message "auth.login.resetSuccess"/>
            </div>
        </#if>

        <#if error>
            <div class="alert alert--error">
                <@spring.message "auth.login.error"/>
            </div>
        </#if>

        <label class="field">

            <@spring.message "auth.login.email"/>

            <input class="input"
                   type="email"
                   id="email"
                   name="email"
                   placeholder="name@example.com"
                   autocomplete="email">

        </label>

        <label class="field">

            <@spring.message "auth.login.password"/>

            <input class="input"
                   type="password"
                   id="password"
                   name="password"
                   placeholder="<@spring.message 'auth.login.passwordPlaceholder'/>"
                   autocomplete="current-password">

        </label>

        <a href="/forgot-password" class="forgot">
            <@spring.message "auth.login.forgot"/>
        </a>

        <button type="submit"
                class="btn btn--primary btn--block">

            <@spring.message "auth.login.submit"/>

        </button>

    </form>

</@l.auth>

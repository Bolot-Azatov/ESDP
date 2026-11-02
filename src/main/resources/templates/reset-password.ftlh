
<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>

<#assign pageTitle><@spring.message "auth.reset.title"/></#assign>

<@l.auth title=pageTitle tab="">

    <form class="tab-panel"
          method="post"
          action="/reset-password">

        <#if _csrf??>
            <input type="hidden"
                   name="${_csrf.parameterName}"
                   value="${_csrf.token}"/>
        </#if>

        <input type="hidden"
               name="token"
               value="${(resetPasswordForm.token)!''}">

        <h2>
            <@spring.message "auth.reset.title"/>
        </h2>

        <label class="field">

            <@spring.message "auth.reset.password"/>

            <input class="input"
                   type="password"
                   id="password"
                   name="password"
                   placeholder="<@spring.message 'auth.reset.passwordPlaceholder'/>"
                   autocomplete="new-password">

            <@spring.bind "resetPasswordForm.password"/>

            <#if spring.status.errorMessages?has_content>
                <span class="field-error">
                    ${spring.status.errorMessages?first}
                </span>
            </#if>

        </label>

        <label class="field">

            <@spring.message "auth.reset.confirmPassword"/>

            <input class="input"
                   type="password"
                   id="confirmPassword"
                   name="confirmPassword"
                   autocomplete="new-password">

            <@spring.bind "resetPasswordForm.confirmPassword"/>

            <#if spring.status.errorMessages?has_content>
                <span class="field-error">
                    ${spring.status.errorMessages?first}
                </span>
            </#if>

        </label>

        <button type="submit"
                class="btn btn--primary btn--block">

            <@spring.message "auth.reset.submit"/>

        </button>

    </form>

</@l.auth>

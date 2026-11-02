
<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>

<#assign pageTitle><@spring.message "auth.forgot.title"/></#assign>

<@l.auth title=pageTitle tab="">

    <form class="tab-panel"
          method="post"
          action="/forgot-password">

        <#if _csrf??>
            <input type="hidden"
                   name="${_csrf.parameterName}"
                   value="${_csrf.token}"/>
        </#if>

        <h2>
            <@spring.message "auth.forgot.title"/>
        </h2>

        <p>
            <@spring.message "auth.forgot.description"/>
        </p>

        <label class="field">

            <@spring.message "auth.forgot.email"/>

            <input class="input"
                   type="email"
                   id="email"
                   name="email"
                   placeholder="name@example.com"
                   autocomplete="email">

            <#if emailError?? && emailError>
                <span class="field-error">
                    <@spring.message "auth.forgot.email.required"/>
                </span>
            </#if>

        </label>

        <button type="submit"
                class="btn btn--primary btn--block">

            <@spring.message "auth.forgot.submit"/>

        </button>

        <a href="/login" class="back-link">
            <@spring.message "auth.forgot.back"/>
        </a>

    </form>

</@l.auth>

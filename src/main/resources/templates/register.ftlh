<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>

<#assign pageTitle><@spring.message "auth.register.title"/></#assign>

<@l.auth title=pageTitle tab="register">

    <form class="tab-panel" method="post" action="/register">

        <#if _csrf??>
            <input type="hidden"
                   name="${_csrf.parameterName}"
                   value="${_csrf.token}"/>
        </#if>

        <h2>
            <@spring.message "auth.register.title"/>
        </h2>

        <label class="field">

            <@spring.message "auth.register.name"/>

            <input class="input"
                   type="text"
                   id="name"
                   name="name"
                   value="${(registerForm.name)!''}"
                   autocomplete="given-name">

            <@spring.bind "registerForm.name"/>

            <#if spring.status.errorMessages?has_content>
                <span class="field-error">
                    ${spring.status.errorMessages?first}
                </span>
            </#if>

        </label>


        <label class="field">

            <@spring.message "auth.register.lastName"/>

            <input class="input"
                   type="text"
                   id="lastName"
                   name="lastName"
                   value="${(registerForm.lastName)!''}"
                   autocomplete="family-name">

            <@spring.bind "registerForm.lastName"/>

            <#if spring.status.errorMessages?has_content>
                <span class="field-error">
                    ${spring.status.errorMessages?first}
                </span>
            </#if>

        </label>


        <label class="field">

            <@spring.message "auth.register.email"/>

            <input class="input"
                   type="email"
                   id="email"
                   name="email"
                   value="${(registerForm.email)!''}"
                   placeholder="name@example.com"
                   autocomplete="email">

            <@spring.bind "registerForm.email"/>

            <#if spring.status.errorMessages?has_content>
                <span class="field-error">
                    ${spring.status.errorMessages?first}
                </span>
            </#if>

        </label>


        <label class="field">

            <@spring.message "auth.register.password"/>

            <input class="input"
                   type="password"
                   id="password"
                   name="password"
                   placeholder="<@spring.message 'auth.register.passwordPlaceholder'/>"
                   autocomplete="new-password">

            <@spring.bind "registerForm.password"/>

            <#if spring.status.errorMessages?has_content>
                <span class="field-error">
                    ${spring.status.errorMessages?first}
                </span>
            </#if>

        </label>


        <label class="field">

            <@spring.message "auth.register.confirmPassword"/>

            <input class="input"
                   type="password"
                   id="confirmPassword"
                   name="confirmPassword"
                   autocomplete="new-password">

            <@spring.bind "registerForm.confirmPassword"/>

            <#if spring.status.errorMessages?has_content>
                <span class="field-error">
                    ${spring.status.errorMessages?first}
                </span>
            </#if>

        </label>


        <div>

            <label class="agreement-label">

                <input type="checkbox"
                       id="agreement"
                       name="agreement"
                       value="true"
                       <#if (registerForm.agreement)!false>checked</#if>>

                <@spring.message "auth.register.agreementStart"/>

                <a href="/legal/offer"
                   target="_blank"
                   rel="noopener">
                    <@spring.message "auth.register.offer"/>
                </a>,

                <a href="/legal/privacy"
                   target="_blank"
                   rel="noopener">
                    <@spring.message "auth.register.privacy"/>
                </a>

                <@spring.message "auth.register.agreementAnd"/>

                <a href="/legal/personal-data"
                   target="_blank"
                   rel="noopener">
                    <@spring.message "auth.register.personalData"/>
                </a>

            </label>

            <@spring.bind "registerForm.agreement"/>

            <#if spring.status.errorMessages?has_content>
                <span class="field-error">
                    ${spring.status.errorMessages?first}
                </span>
            </#if>

        </div>

        <button type="submit"
                class="btn btn--primary btn--block">

            <@spring.message "auth.register.submit"/>

        </button>

    </form>

</@l.auth>

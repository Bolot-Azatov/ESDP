
<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>

<#assign pageTitle><@spring.message "auth.verify.title"/></#assign>

<@l.auth title=pageTitle tab="">

    <div class="tab-panel">

        <h2>
            <@spring.message "auth.verify.title"/>
        </h2>

        <#if verificationSent??>

            <div class="alert alert--success">
                <@spring.message "auth.verify.sent"/>
            </div>

        <#elseif verificationFailed??>

            <div class="alert alert--error">
                <@spring.message "auth.verify.failed"/>
            </div>

        <#elseif resendSecondsLeft??>

            <div class="alert alert--error">
                <@spring.message "auth.verify.waitStart"/>
                ${resendSecondsLeft}
                <@spring.message "auth.verify.waitEnd"/>
            </div>

        </#if>

        <p>
            <@spring.message "auth.verify.instructionsStart"/>
            ${currentUser.email}.
            <@spring.message "auth.verify.instructionsEnd"/>
        </p>

        <form method="post" action="/verify/resend">

            <#if _csrf??>
                <input type="hidden"
                       name="${_csrf.parameterName}"
                       value="${_csrf.token}"/>
            </#if>

            <button type="submit"
                    class="btn btn--primary btn--block">

                <@spring.message "auth.verify.resend"/>

            </button>

        </form>

        <form method="post" action="/logout">

            <#if _csrf??>
                <input type="hidden"
                       name="${_csrf.parameterName}"
                       value="${_csrf.token}"/>
            </#if>

            <button type="submit"
                    class="btn btn-secondary btn--block">

                <@spring.message "auth.verify.logout"/>

            </button>

        </form>

    </div>

</@l.auth>

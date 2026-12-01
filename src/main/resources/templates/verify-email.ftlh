<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>

<#assign pageTitle><@spring.message "auth.verify.title"/></#assign>

<@l.auth title=pageTitle status=true>

    <div class="status-icon"><span class="envelope"><i class="bi bi-envelope-at"></i></span><span class="badge-dot">1</span></div>

    <div>
        <h2><@spring.message "auth.verify.title"/></h2>
        <p class="auth-card__sub mb-2"><@spring.message "auth.verify.instructionsStart"/></p>
        <p class="mb-3"><span class="email-pill"><i class="bi bi-envelope"></i> ${currentUser.email}</span></p>
        <p class="auth-card__sub"><@spring.message "auth.verify.instructionsEnd"/></p>
    </div>

    <#if verificationSent?? || verificationFailed?? || resendSecondsLeft??>
        <div>
            <#if verificationSent??>
                <div class="auth-alert auth-alert--success"><i class="bi bi-send-check"></i><span><@spring.message "auth.verify.sent"/></span></div>
            <#elseif verificationFailed??>
                <div class="auth-alert auth-alert--error" role="alert"><i class="bi bi-exclamation-circle"></i><span><@spring.message "auth.verify.failed"/></span></div>
            <#elseif resendSecondsLeft??>
                <#assign waitText = (resendSecondsLeft / 60)?floor?c + ":" + (resendSecondsLeft % 60)?string("00")>
                <div class="auth-alert auth-alert--info"><i class="bi bi-hourglass-split"></i><span>${springMacroRequestContext.getMessage("auth.verify.wait", [waitText])}</span></div>
            </#if>
        </div>
    </#if>

    <div>
        <form method="post" action="/verify/resend">
            <#if _csrf??>
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            </#if>
            <button type="submit" class="btn btn-primary w-100 btn-submit btn-resend"<#if resendSecondsLeft??> data-seconds-left="${resendSecondsLeft?c}"</#if>><@spring.message "auth.verify.resend"/></button>
        </form>
        <form method="post" action="/logout" class="mt-3">
            <#if _csrf??>
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            </#if>
            <button type="submit" class="link-btn"><i class="bi bi-box-arrow-right me-1"></i> <@spring.message "auth.verify.logout"/></button>
        </form>
    </div>

</@l.auth>

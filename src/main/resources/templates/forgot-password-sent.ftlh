<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>

<#assign pageTitle><@spring.message "auth.forgotSent.title"/></#assign>

<@l.auth title=pageTitle status=true>

    <div class="status-icon"><span class="envelope"><i class="bi bi-envelope-paper"></i></span><span class="badge-dot">1</span></div>

    <div>
        <h2><@spring.message "auth.forgotSent.title"/></h2>
        <p class="auth-card__sub"><@spring.message "auth.forgotSent.description"/></p>
    </div>

    <ol class="next-steps">
        <li><@spring.message "auth.forgotSent.step1"/></li>
        <li><@spring.message "auth.forgotSent.step2"/></li>
        <li><@spring.message "auth.forgotSent.step3"/></li>
    </ol>

    <div>
        <p class="text-secondary small mb-0">
            <@spring.message "auth.forgotSent.noLetter"/>
            <a href="/forgot-password" class="fw-bold text-decoration-none"><@spring.message "auth.forgotSent.resend"/></a>
        </p>
        <a href="/login" class="back-link"><i class="bi bi-arrow-left"></i> <@spring.message "auth.forgot.back"/></a>
    </div>

</@l.auth>

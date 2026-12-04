<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>

<#assign pageTitle>
    <@spring.message "auth.rateLimit.title"/>
</#assign>

<@l.auth title=pageTitle status=true>

    <div class="status-icon">
        <i class="bi bi-clock-history"></i>
    </div>

    <h2>
        <@spring.message "auth.rateLimit.title"/>
    </h2>

    <p class="auth-card__sub">
        ${springMacroRequestContext.getMessage(
        "auth.rateLimit.exceeded",
        [rateLimitMinutes?c]
        )}
    </p>

    <a href="${backUrl}" class="btn btn-primary w-100">
        <@spring.message "auth.rateLimit.back"/>
    </a>

</@l.auth>
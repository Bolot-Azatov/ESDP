<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>

<#assign pageTitle><@spring.message "auth.resetInvalid.title"/></#assign>

<@l.auth title=pageTitle status=true>

    <div class="status-icon status-icon--danger">
        <svg class="draw-icon" viewBox="0 0 52 52" aria-hidden="true"><path d="M17 17 L35 35"/><path d="M35 17 L17 35"/></svg>
    </div>

    <div>
        <h2><@spring.message "auth.resetInvalid.title"/></h2>
        <p class="auth-card__sub"><@spring.message "auth.resetInvalid.description"/></p>
    </div>

    <div>
        <a href="/forgot-password" class="btn btn-primary w-100 btn-submit d-flex align-items-center justify-content-center">
            <@spring.message "auth.resetInvalid.retry"/> <i class="bi bi-arrow-repeat ms-2"></i>
        </a>
        <a href="/login" class="back-link"><i class="bi bi-arrow-left"></i> <@spring.message "auth.forgot.back"/></a>
    </div>

</@l.auth>

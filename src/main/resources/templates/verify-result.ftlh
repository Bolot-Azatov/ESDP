<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>

<#assign pageTitle><@spring.message "auth.verifyResult.title"/></#assign>

<@l.auth title=pageTitle status=true>

    <#if verified>
        <div class="status-icon status-icon--success"<#if !alreadyVerified> data-confetti</#if>>
            <svg class="draw-icon" viewBox="0 0 52 52" aria-hidden="true"><path d="M14 27 L23 36 L39 18"/></svg>
        </div>
        <div>
            <h2><#if alreadyVerified><@spring.message "auth.verifyResult.alreadyTitle"/><#else><@spring.message "auth.verifyResult.successTitle"/></#if></h2>
            <p class="auth-card__sub"><#if alreadyVerified><@spring.message "auth.verifyResult.already"/><#else><@spring.message "auth.verifyResult.success"/></#if></p>
        </div>
    <#else>
        <div class="status-icon status-icon--danger">
            <svg class="draw-icon" viewBox="0 0 52 52" aria-hidden="true"><path d="M17 17 L35 35"/><path d="M35 17 L17 35"/></svg>
        </div>
        <div>
            <h2><@spring.message "auth.verifyResult.invalidTitle"/></h2>
            <p class="auth-card__sub"><@spring.message "auth.verifyResult.invalid"/></p>
        </div>
    </#if>

    <div>
        <#if currentUser??>
            <a href="/cabinet" class="btn btn-primary w-100 btn-submit d-flex align-items-center justify-content-center">
                <@spring.message "nav.cabinet"/> <i class="bi bi-arrow-right ms-2"></i>
            </a>
        <#else>
            <a href="/login" class="btn btn-primary w-100 btn-submit d-flex align-items-center justify-content-center">
                <@spring.message "auth.login.submit"/> <i class="bi bi-arrow-right ms-2"></i>
            </a>
        </#if>
    </div>

</@l.auth>

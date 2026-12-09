<#macro widget alertClass="auth-alert auth-alert--error">
    <#if (captchaError!false)>
        <div class="${alertClass} mb-3" role="alert">
            <i class="bi bi-exclamation-circle"></i>
            <span>${springMacroRequestContext.getMessage("captcha.error")}</span>
        </div>
    </#if>
    <#if captchaSiteKey??>
        <div class="cf-turnstile mb-3" data-sitekey="${captchaSiteKey}"></div>
        <script src="https://challenges.cloudflare.com/turnstile/v0/api.js" async defer></script>
    </#if>
</#macro>

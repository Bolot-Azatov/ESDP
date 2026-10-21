<#import "/spring.ftl" as spring/>
<#import "layout.ftlh" as l>

<@l.auth title="Новый пароль" tab="">
    <form class="tab-panel" method="post" action="/reset-password">
        <#if _csrf??>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        </#if>

        <input type="hidden" name="token" value="${(resetPasswordForm.token)!''}">

        <h2>Новый пароль</h2>

        <label class="field">
            Новый пароль
            <input class="input" type="password" id="password" name="password" placeholder="Не менее 8 символов" autocomplete="new-password">
            <@spring.bind "resetPasswordForm.password"/>
            <#if spring.status.errorMessages?has_content>
                <span class="field-error">${spring.status.errorMessages?first}</span>
            </#if>
        </label>

        <label class="field">
            Повторите пароль
            <input class="input" type="password" id="confirmPassword" name="confirmPassword" autocomplete="new-password">
            <@spring.bind "resetPasswordForm.confirmPassword"/>
            <#if spring.status.errorMessages?has_content>
                <span class="field-error">${spring.status.errorMessages?first}</span>
            </#if>
        </label>

        <button type="submit" class="btn btn--primary btn--block">Сохранить пароль</button>
    </form>
</@l.auth>
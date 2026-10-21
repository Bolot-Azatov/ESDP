<#import "/spring.ftl" as spring/>
<#import "layout.ftlh" as l>

<@l.auth title="Регистрация" tab="register">
    <form class="tab-panel" method="post" action="/register">
        <#if _csrf??>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        </#if>

        <h2>Регистрация</h2>

        <label class="field">
            Имя
            <input class="input" type="text" id="name" name="name" value="${(registerForm.name)!''}" autocomplete="given-name">
            <@spring.bind "registerForm.name"/>
            <#if spring.status.errorMessages?has_content>
                <span class="field-error">${spring.status.errorMessages?first}</span>
            </#if>
        </label>

        <label class="field">
            Фамилия
            <input class="input" type="text" id="lastName" name="lastName" value="${(registerForm.lastName)!''}" autocomplete="family-name">
            <@spring.bind "registerForm.lastName"/>
            <#if spring.status.errorMessages?has_content>
                <span class="field-error">${spring.status.errorMessages?first}</span>
            </#if>
        </label>

        <label class="field">
            Электронная почта
            <input class="input" type="email" id="email" name="email" value="${(registerForm.email)!''}" placeholder="name@example.com" autocomplete="email">
            <@spring.bind "registerForm.email"/>
            <#if spring.status.errorMessages?has_content>
                <span class="field-error">${spring.status.errorMessages?first}</span>
            </#if>
        </label>

        <label class="field">
            Пароль
            <input class="input" type="password" id="password" name="password" placeholder="Не менее 8 символов" autocomplete="new-password">
            <@spring.bind "registerForm.password"/>
            <#if spring.status.errorMessages?has_content>
                <span class="field-error">${spring.status.errorMessages?first}</span>
            </#if>
        </label>

        <label class="field">
            Повторите пароль
            <input class="input" type="password" id="confirmPassword" name="confirmPassword" autocomplete="new-password">
            <@spring.bind "registerForm.confirmPassword"/>
            <#if spring.status.errorMessages?has_content>
                <span class="field-error">${spring.status.errorMessages?first}</span>
            </#if>
        </label>

        <div>
            <label class="agreement-label">
                <input type="checkbox" id="agreement" name="agreement" value="true"
                       <#if (registerForm.agreement)!false>checked</#if>>
                Я принимаю
                <a href="/legal/offer" target="_blank" rel="noopener">оферту</a>,
                <a href="/legal/privacy" target="_blank" rel="noopener">политику конфиденциальности</a>
                и
                <a href="/legal/personal-data" target="_blank" rel="noopener">согласие на обработку данных</a>
            </label>
            <@spring.bind "registerForm.agreement"/>
            <#if spring.status.errorMessages?has_content>
                <span class="field-error">${spring.status.errorMessages?first}</span>
            </#if>
        </div>

        <button type="submit" class="btn btn--primary btn--block">Зарегистрироваться</button>
    </form>
</@l.auth>

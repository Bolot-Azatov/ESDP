<#import "layout.ftlh" as l>

<@l.auth title="Восстановление пароля" tab="">
    <form class="tab-panel" method="post" action="/forgot-password">
        <#if _csrf??>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        </#if>

        <h2>Восстановление пароля</h2>

        <p>Введите email, который вы указали при регистрации. Мы отправим на него ссылку для смены пароля.</p>

        <label class="field">
            Электронная почта
            <input class="input" type="email" id="email" name="email" placeholder="name@example.com" autocomplete="email">
            <#if emailError??>
                <span class="field-error">${emailError}</span>
            </#if>
        </label>

        <button type="submit" class="btn btn--primary btn--block">Отправить ссылку</button>

        <a href="/login" class="back-link">Вернуться ко входу</a>
    </form>
</@l.auth>
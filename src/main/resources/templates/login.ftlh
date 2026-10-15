<#import "layout.ftlh" as l>

<@l.auth title="Вход" tab="login">
    <form class="tab-panel" method="post" action="/login">
        <#if _csrf??>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        </#if>

        <h2>С возвращением</h2>

        <#if registered>
            <div class="alert alert--success">Регистрация прошла успешно. Мы отправили письмо для подтверждения почты. Теперь можно войти</div>
        </#if>

        <#if reset>
            <div class="alert alert--success">Пароль изменён. Войдите с новым паролем</div>
        </#if>

        <#if error>
            <div class="alert alert--error">Неверный email или пароль</div>
        </#if>

        <label class="field">
            Электронная почта
            <input class="input" type="email" id="email" name="email" placeholder="name@example.com" autocomplete="email">
        </label>

        <label class="field">
            Пароль
            <input class="input" type="password" id="password" name="password" placeholder="Введите пароль" autocomplete="current-password">
        </label>

        <a href="/forgot-password" class="forgot">Забыли пароль?</a>

        <button type="submit" class="btn btn--primary btn--block">Войти</button>
    </form>
</@l.auth>
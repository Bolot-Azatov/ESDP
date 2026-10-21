<#import "layout.ftlh" as l>

<@l.auth title="Подтверждение почты" tab="">
    <div class="tab-panel">
        <#if verified>
            <h2>Почта подтверждена</h2>

            <div class="alert alert--success">Ваш email успешно подтверждён.</div>

            <a href="/login" class="btn btn--primary btn--block">Войти</a>
        <#else>
            <h2>Ссылка недействительна или устарела</h2>

            <div class="alert alert--error">Войдите в аккаунт и запросите письмо повторно.</div>

            <a href="/login" class="btn btn--primary btn--block">Войти</a>
        </#if>
    </div>
</@l.auth>

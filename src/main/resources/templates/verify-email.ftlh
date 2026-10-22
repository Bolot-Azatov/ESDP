<#import "layout.ftlh" as l>

<@l.auth title="Подтвердите почту" tab="">
    <div class="tab-panel">
        <h2>Подтвердите почту</h2>

        <#if verificationSent??>
            <div class="alert alert--success">Письмо отправлено. Если его нет во «Входящих», проверьте папку «Спам».</div>
        <#elseif verificationFailed??>
            <div class="alert alert--error">Не удалось отправить письмо, попробуйте позже.</div>
        <#elseif resendSecondsLeft??>
            <div class="alert alert--error">Письмо уже отправлено. Повторно отправить можно через ${resendSecondsLeft} сек.</div>
        </#if>

        <p>Мы отправили письмо со ссылкой на ${currentUser.email}. Перейдите по ней, чтобы открыть личный кабинет.</p>

        <form method="post" action="/verify/resend">
            <#if _csrf??>
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            </#if>
            <button type="submit" class="btn btn--primary btn--block">Отправить письмо ещё раз</button>
        </form>

        <form method="post" action="/logout">
            <#if _csrf??>
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            </#if>
            <button type="submit" class="btn btn-secondary btn--block">Выйти</button>
        </form>
    </div>
</@l.auth>

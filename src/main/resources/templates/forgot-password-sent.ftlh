<#import "layout.ftlh" as l>

<@l.auth title="Проверьте почту" tab="">
    <div class="tab-panel">
        <h2>Проверьте почту</h2>

        <div class="alert alert--success">
            Если такой email зарегистрирован, мы отправили на него письмо со ссылкой. Проверьте почту.
        </div>

        <a href="/login" class="back-link">Вернуться ко входу</a>
    </div>
</@l.auth>
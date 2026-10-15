<#import "layout.ftlh" as l>

<@l.auth title="Ссылка недействительна" tab="">
    <div class="tab-panel">
        <h2>Ссылка недействительна или устарела</h2>

        <div class="alert alert--error">
            Возможно, срок действия ссылки истёк или она уже была использована.
        </div>

        <a href="/forgot-password" class="btn btn--primary btn--block">Запросить ещё раз</a>
    </div>
</@l.auth>
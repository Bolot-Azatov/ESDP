<#import "layout.ftlh" as l>
<@l.main title="Курс недоступен">
    <section class="section">
        <div class="wrap">
            <h1 class="h2">Курс недоступен</h1>
            <p>Доступ не куплен или закончился.</p>
            <p>
                <a href="/courses/${courseId}" class="btn btn--primary">Перейти к курсу</a>
                <a href="/courses" class="btn">Все курсы</a>
            </p>
        </div>
    </section>
</@l.main>
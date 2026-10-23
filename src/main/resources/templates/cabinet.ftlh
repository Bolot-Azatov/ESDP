<#import "macros/cabinet.ftlh" as c>

<@c.cabinet title="Мой кабинет" active="home">

    <#if hasCourses>
        <section class="card active-course">
            <h2>Моё обучение</h2>
            <p class="active-course__hint">Продолжайте с того места, на котором остановились</p>

            <h3 class="active-course__title">${course.title}</h3>
            <#if lastItem??>
                <p class="active-course__module">Модуль ${moduleNumber} из ${moduleCount}</p>
            </#if>

            <div class="big-bar" role="progressbar" aria-valuenow="${percent?c}" aria-valuemin="0" aria-valuemax="100">
                <div class="big-bar__fill" style="width: ${percent?c}%"></div>
            </div>
            <p class="active-course__percent">${percent}% программы завершено</p>

            <#if lastItem??>
                <a href="/learn/${course.id?c}/lessons/${lastItem.id?c}" class="btn btn--primary">Продолжить обучение</a>
            <#else>
                <p class="active-course__hint">Материалы курса скоро появятся</p>
            </#if>
        </section>
    <#else>
        <div class="card" style="text-align: center; padding: 48px 20px;">
            <p style="font-size: 18px; margin-bottom: 20px; color: var(--color-muted);">
                У вас пока нет курсов
            </p>
            <a href="/courses" class="btn btn--primary">Посмотреть программы</a>
        </div>
    </#if>

</@c.cabinet>

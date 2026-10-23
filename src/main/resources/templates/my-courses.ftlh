<#import "macros/cabinet.ftlh" as c>

<@c.cabinet title="Мои курсы" active="courses">

    <#if courses?has_content>
        <div class="my-courses">
            <#list courses as item>
                <section class="card my-course">
                    <h2>${item.course.title}</h2>

                    <div class="big-bar" role="progressbar" aria-valuenow="${item.percent?c}" aria-valuemin="0" aria-valuemax="100">
                        <div class="big-bar__fill" style="width: ${item.percent?c}%"></div>
                    </div>
                    <p class="my-course__meta">${item.percent}% программы завершено</p>
                    <p class="my-course__meta">Доступ до ${item.accessEndDateText}</p>

                    <#if item.lastItem??>
                        <a href="/learn/${item.course.id?c}/lessons/${item.lastItem.id?c}" class="btn btn--primary">Открыть</a>
                    <#else>
                        <p class="my-course__meta">Материалы курса скоро появятся</p>
                    </#if>
                </section>
            </#list>
        </div>
    <#else>
        <div class="card" style="text-align: center; padding: 48px 20px;">
            <p style="font-size: 18px; margin-bottom: 20px; color: var(--color-muted);">
                У вас пока нет курсов
            </p>
            <a href="/courses" class="btn btn--primary">Посмотреть программы</a>
        </div>
    </#if>

</@c.cabinet>

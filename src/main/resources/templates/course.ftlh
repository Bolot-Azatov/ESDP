<#import "layout.ftlh" as l>
<@l.main title=course.title>

    <section class="wrap">
        <nav class="crumbs" aria-label="Навигация">
            <a href="/">Главная</a> / <a href="/courses">Курсы</a> / <span>${course.title}</span>
        </nav>

        <div class="course-hero">
            <div class="course-hero__main course-card--blue">
                <span class="tags">
                    <span class="tag">Курс ${course.sortOrder}</span>
                    <span class="tag">${structure.modules?size} модулей</span>
                    <span class="tag">Онлайн</span>
                </span>

                <h1>${course.title}</h1>

                <#if descriptionHtml?has_content>
                    <link rel="stylesheet" href="/css/content.css">
                    <div class="lead content">${descriptionHtml?no_esc}</div>
                </#if>

                <#if course.formatInfo?has_content || course.durationInfo?has_content>
                    <div class="facts">
                        <#if course.formatInfo?has_content>
                            <div class="fact"><span>Формат</span><b>${course.formatInfo}</b></div>
                        </#if>
                        <#if course.durationInfo?has_content>
                            <div class="fact"><span>Продолжительность</span><b>${course.durationInfo}</b></div>
                        </#if>
                    </div>
                </#if>
            </div>

            <aside class="card buy-card">
                <#if course.coverUrl?has_content>
                    <img class="buy-card__cover" src="${course.coverUrl}" alt="${course.title}">
                <#else>
                    <div class="buy-card__cover">Обложка курса</div>
                </#if>

                <div>
                    <span class="muted">Стоимость</span>
                    <div class="buy-card__price">${course.price?string("#,##0")} ${course.currency}</div>
                    <span class="muted">Доступ на ${course.accessDurationDays} дней</span>
                </div>

                <#if hasAccess>
                    <p class="buy-card__status">Курс уже доступен</p>
                    <a class="btn btn--primary btn--block" href="/cabinet">Перейти к обучению</a>
                <#elseif currentUser??>
                    <form method="post" action="/courses/${course.id}/buy">
                        <#if _csrf??>
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                        </#if>
                        <button class="btn btn--primary btn--block" type="submit">Купить курс</button>
                    </form>
                <#else>
                    <a class="btn btn--primary btn--block" href="/courses/${course.id}/buy">Войти и купить</a>
                </#if>

                <a class="btn btn--ghost btn--block" href="#program">Смотреть программу</a>
            </aside>
        </div>
    </section>

    <#if course.audience?has_content || course.problems?has_content>
        <section class="section">
            <div class="wrap">
                <#if course.audience?has_content>
                    <div class="section__head">
                        <span class="eyebrow">Для кого</span>
                        <h2 class="h2">Для кого этот курс</h2>
                    </div>
                    <div class="audience">
                        <#assign n = 0>
                        <#list course.audience?split("\n") as line>
                            <#if line?trim?has_content>
                                <#assign n = n + 1>
                                <div><b>${n?string("00")}</b>${line?trim}</div>
                            </#if>
                        </#list>
                    </div>
                </#if>

                <#if course.problems?has_content>
                    <h3 class="course-subtitle">Какие задачи решает курс</h3>
                    <div class="chips">
                        <#list course.problems?split("\n") as line>
                            <#if line?trim?has_content>
                                <span class="chip">${line?trim}</span>
                            </#if>
                        </#list>
                    </div>
                </#if>
            </div>
        </section>
    </#if>

    <#if course.results?has_content>
        <section class="section section--soft">
            <div class="wrap split">
                <div class="split__head">
                    <span class="eyebrow">Результаты обучения</span>
                    <h2 class="h2">После курса вы сможете</h2>
                </div>
                <div class="split__body">
                    <ul class="checklist">
                        <#list course.results?split("\n") as line>
                            <#if line?trim?has_content>
                                <li>✓ ${line?trim}</li>
                            </#if>
                        </#list>
                    </ul>
                </div>
            </div>
        </section>
    </#if>

    <section class="section" id="program">
        <div class="wrap">
            <div class="section__head section__head--row">
                <div>
                    <span class="eyebrow">Программа</span>
                    <h2 class="h2">${structure.modules?size} модулей курса</h2>
                </div>
                <span class="muted">Нажмите на модуль, чтобы увидеть цель</span>
            </div>

            <div class="accordion">
                <#list structure.modules as moduleView>
                    <details class="acc__item" <#if moduleView?is_first>open</#if>>
                        <summary class="acc__btn">
                            <span class="acc__num">${moduleView.number}</span>
                            <span class="acc__title">${moduleView.module.title}</span>
                            <span class="acc__sign" aria-hidden="true"></span>
                        </summary>
                        <#if moduleView.module.goal?has_content>
                            <div class="acc__panel">${moduleView.module.goal}</div>
                        </#if>
                    </details>
                </#list>
            </div>

            <h3 class="course-subtitle">В каждом модуле</h3>
            <div class="chips">
                <span class="chip">Теория</span>
                <span class="chip">Практики</span>
                <span class="chip">Нейроритуалы</span>
                <span class="chip">Нейротренировки</span>
                <span class="chip">Диагностика</span>
                <span class="chip">Материалы</span>
            </div>
        </div>
    </section>

    <#if course.materialsInfo?has_content || course.curatorInfo?has_content || course.certificateRules?has_content>
        <section class="section section--soft">
            <div class="wrap">
                <#if course.materialsInfo?has_content>
                    <div class="section__head">
                        <span class="eyebrow">Состав материалов</span>
                        <h2 class="h2">Из чего состоит курс</h2>
                    </div>
                    <div class="materials">
                        <#list course.materialsInfo?split("\n") as line>
                            <#if line?trim?has_content>
                                <div class="card material">${line?trim}</div>
                            </#if>
                        </#list>
                    </div>
                </#if>

                <#if course.curatorInfo?has_content>
                    <div class="curator-band">
                        <span class="avatar">Куратор</span>
                        <div class="curator-band__text">
                            <b>Кураторское сопровождение</b>
                            <p>${course.curatorInfo}</p>
                        </div>
                    </div>
                </#if>

                <#if course.certificateRules?has_content>
                    <div class="cert">
                        <span class="cert__icon" aria-hidden="true">🎓</span>
                        <div>
                            <b>Сертификат</b>
                            <span>${course.certificateRules}</span>
                        </div>
                    </div>
                </#if>
            </div>
        </section>
    </#if>

    <section class="wrap">
        <p class="disclaimer">Курс носит образовательный характер и не заменяет консультацию врача.</p>
    </section>

</@l.main>
<#import "layout.ftlh" as l>

<@l.main title="Об эксперте">
    <section class="section" id="expert">
        <div class="wrap expert">
            <div class="expert__photo">
                <img src="/css/images/expert-placeholder.svg" alt="Фото эксперта">
                <div class="expert__caption">
                    <b>[Имя Фамилия]</b>
                    <span>Основатель Brain Ecology · [специализация]</span>
                </div>
            </div>

            <div class="expert__info">
                <span class="eyebrow">Эксперт</span>
                <h1 class="h2">Автор методологии</h1>
                <p class="lead">[Текст от заказчика.] Краткое представление эксперта: кто он, чем занимается и почему создал школу Brain Ecology.</p>

                <div class="grid grid--3">
                    <div class="tile">
                        <b class="big">[N] лет</b>
                        <span>практики</span>
                    </div>
                    <div class="tile">
                        <b class="big">[N]</b>
                        <span>учеников</span>
                    </div>
                    <div class="tile">
                        <b class="big">[N]</b>
                        <span>публикаций</span>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <section class="section section--soft" id="biography">
        <div class="wrap split">
            <div class="split__head">
                <span class="eyebrow">Биография</span>
                <h2 class="h2">Профессиональный путь</h2>
            </div>

            <div class="split__body">
                <p class="lead">[Текст от заказчика.] Образование, где учился и какие курсы проходил.</p>
                <p class="lead">[Текст от заказчика.] Опыт работы: где и с кем работал, какие проекты вёл.</p>
                <p class="lead">[Текст от заказчика.] Достижения, публикации и выступления.</p>
            </div>
        </div>
    </section>

    <section class="section" id="approach">
        <div class="wrap">
            <div class="section__head">
                <span class="eyebrow">Профессиональный подход</span>
                <h2 class="h2">Как эксперт работает с учениками</h2>
            </div>

            <div class="grid grid--3">
                <article class="card">
                    <h3>Опора на науку</h3>
                    <p>[Текст от заказчика.] Все рекомендации основаны на исследованиях о работе мозга.</p>
                </article>
                <article class="card">
                    <h3>Личный подход</h3>
                    <p>[Текст от заказчика.] Программа подстраивается под цели и состояние человека.</p>
                </article>
                <article class="card">
                    <h3>Практика каждый день</h3>
                    <p>[Текст от заказчика.] Знания сразу превращаются в простые ежедневные привычки.</p>
                </article>
            </div>
        </div>
    </section>
</@l.main>
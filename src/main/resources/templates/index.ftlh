<#import "layout.ftlh" as l>
<@l.main title="Главная">
    <section class="hero">
        <div class="hero__panel">
            <span class="hero__chip">Цифровая образовательная экосистема</span>

            <h1 class="hero__title">Здоровье мозга.<br>Восстановление. Развитие.</h1>

            <p class="hero__lead">Обучение, практики, нейротренировки и полезные привычки в одной системе — с поддержкой куратора и понятной оценкой прогресса.</p>

            <div class="hero__actions">
                <a href="/courses" class="btn btn--primary">Познакомиться с программами</a>
            </div>

            <div class="hero__stats">
                <div>
                    <b>24 модуля</b>
                    <span>в двух стартовых курсах</span>
                </div>
                <div>
                    <b>5 шагов</b>
                    <span>методологии в каждом модуле</span>
                </div>
                <div>
                    <b>Куратор</b>
                    <span>сопровождает обучение</span>
                </div>
            </div>
        </div>
    </section>

    <section class="section" id="mission">
        <div class="wrap split">
            <div class="split__head">
                <span class="eyebrow">Миссия</span>
                <h2 class="h2">Зачем существует Brain Ecology</h2>
            </div>

            <div class="split__body">
                <p class="lead">[Текст миссии от заказчика.] Мы помогаем людям понимать, как работает мозг, и бережно внедрять изменения в повседневную жизнь — через знания, практику и сопровождение.</p>

                <div class="grid grid--3">
                    <div class="tile">
                        <b>Образование</b>
                        <span>Основы здоровья мозга и тела</span>
                    </div>
                    <div class="tile">
                        <b>Практика</b>
                        <span>Изменения в повседневной жизни</span>
                    </div>
                    <div class="tile">
                        <b>Сопровождение</b>
                        <span>Живой контакт с куратором</span>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <section class="section section--soft" id="directions">
        <div class="wrap">
            <div class="section__head">
                <span class="eyebrow">Три направления</span>
                <h2 class="h2">Восстановление, оздоровление, развитие</h2>
            </div>

            <div class="grid grid--3">
                <article class="card feature">
                    <span class="feature__icon dot--blue">
                        <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M3 12a9 9 0 1 0 3-6.7"/><path d="M3 4v5h5"/></svg>
                    </span>
                    <h3>Восстановление</h3>
                    <p>Сон, отдых, снижение когнитивной перегрузки и последствий сидячей работы.</p>
                </article>

                <article class="card feature">
                    <span class="feature__icon dot--mint">
                        <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 20c0-8 6-14 15-15-1 9-7 15-15 15z"/><path d="M5 20l7-7"/></svg>
                    </span>
                    <h3>Оздоровление</h3>
                    <p>Питание, движение, зрение, эргономика — привычки, которые поддерживают мозг каждый день.</p>
                </article>

                <article class="card feature">
                    <span class="feature__icon dot--sun">
                        <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 18l6-6 4 4 6-8"/><path d="M14 8h6v6"/></svg>
                    </span>
                    <h3>Развитие</h3>
                    <p>Внимание, память, стрессоустойчивость и нейропластичность через тренировки.</p>
                </article>
            </div>
        </div>
    </section>
</@l.main>
<#import "layout.ftlh" as l>

<@l.main title="Контакты">
    <section class="section">
        <div class="wrap">
            <h1>Контакты</h1>

            <div class="grid">
                <div class="card">
                    <h3>Как с нами связаться</h3>
                    <ul class="contact-list">
                        <li><b>Телефон:</b> [Телефон]</li>
                        <li><b>Email:</b> [Email]</li>
                        <li><b>Адрес:</b> [Адрес]</li>
                        <li><b>Время работы:</b> [Время работы]</li>
                    </ul>
                </div>

                <div class="card">
                    <h3>Напишите нам</h3>
                    <form class="contact-form" method="post" action="/contacts">
                        <#if _csrf??>
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                        </#if>

                        <label class="field">
                            Имя
                            <input class="input" type="text" name="name" placeholder="Как к вам обращаться">
                        </label>

                        <label class="field">
                            Email
                            <input class="input" type="email" name="email" placeholder="name@example.com">
                        </label>

                        <label class="field">
                            Сообщение
                            <textarea class="input" name="message" placeholder="Ваш вопрос"></textarea>
                        </label>

                        <button type="submit" class="btn btn--primary btn--block">Отправить</button>
                    </form>
                </div>
            </div>
        </div>
    </section>
</@l.main>
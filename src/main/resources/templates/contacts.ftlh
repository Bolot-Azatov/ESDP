<#import "/spring.ftl" as spring/>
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

                    <#if feedbackSent?? && feedbackSent>
                        <div class="alert alert--success">
                            Спасибо, мы свяжемся с вами
                        </div>
                    </#if>

                    <form class="contact-form" method="post" action="/contacts">
                        <#if _csrf??>
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                        </#if>

                        <label class="field">
                            Имя
                            <input class="input" type="text" id="name" name="name"
                                   value="${(feedbackForm.name)!''}" placeholder="Как к вам обращаться">
                            <@spring.bind "feedbackForm.name"/>
                            <#list spring.status.errorMessages as error>
                                <span class="field-error">${error}</span>
                            </#list>
                        </label>

                        <label class="field">
                            Email
                            <input class="input" type="email" id="email" name="email"
                                   value="${(feedbackForm.email)!''}" placeholder="name@example.com">
                            <@spring.bind "feedbackForm.email"/>
                            <#list spring.status.errorMessages as error>
                                <span class="field-error">${error}</span>
                            </#list>
                        </label>

                        <label class="field">
                            Сообщение
                            <textarea class="input" id="message" name="message"
                                      placeholder="Ваш вопрос">${(feedbackForm.message)!''}</textarea>
                            <@spring.bind "feedbackForm.message"/>
                            <#list spring.status.errorMessages as error>
                                <span class="field-error">${error}</span>
                            </#list>
                        </label>

                        <button type="submit" class="btn btn--primary btn--block">Отправить</button>
                    </form>
                </div>
            </div>
        </div>
    </section>
</@l.main>
<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>

<#assign pageTitle><@spring.message "contacts.page.title"/></#assign>

<@l.main title=pageTitle>

    <section class="section">
        <div class="wrap">

            <h1>
                <@spring.message "contacts.page.title"/>
            </h1>

            <div class="grid">

                <div class="card">

                    <h3>
                        <@spring.message "contacts.info.title"/>
                    </h3>

                    <ul class="contact-list">

                        <li>
                            <b><@spring.message "contacts.info.phone"/></b>
                            <@spring.message "contacts.info.phonePlaceholder"/>
                        </li>

                        <li>
                            <b>Email:</b>
                            [Email]
                        </li>

                        <li>
                            <b><@spring.message "contacts.info.address"/></b>
                            <@spring.message "contacts.info.addressPlaceholder"/>
                        </li>

                        <li>
                            <b><@spring.message "contacts.info.hours"/></b>
                            <@spring.message "contacts.info.hoursPlaceholder"/>
                        </li>

                    </ul>

                </div>


                <div class="card">

                    <h3>
                        <@spring.message "contacts.form.title"/>
                    </h3>

                    <#if feedbackSent?? && feedbackSent>

                        <div class="alert alert--success">
                            <@spring.message "contacts.form.success"/>
                        </div>

                    </#if>


                    <form class="contact-form"
                          method="post"
                          action="/contacts">

                        <#if _csrf??>
                            <input type="hidden"
                                   name="${_csrf.parameterName}"
                                   value="${_csrf.token}"/>
                        </#if>

                        <label class="field">

                            <@spring.message "contacts.form.name"/>

                            <input class="input"
                                   type="text"
                                   id="name"
                                   name="name"
                                   value="${(feedbackForm.name)!''}"
                                   placeholder="<@spring.message 'contacts.form.namePlaceholder'/>">

                            <@spring.bind "feedbackForm.name"/>

                            <#list spring.status.errorMessages as error>
                                <span class="field-error">${error}</span>
                            </#list>

                        </label>


                        <label class="field">

                            Email

                            <input class="input"
                                   type="email"
                                   id="email"
                                   name="email"
                                   value="${(feedbackForm.email)!''}"
                                   placeholder="name@example.com">

                            <@spring.bind "feedbackForm.email"/>

                            <#list spring.status.errorMessages as error>
                                <span class="field-error">${error}</span>
                            </#list>

                        </label>


                        <label class="field">

                            <@spring.message "contacts.form.message"/>

                            <textarea class="input"
                                      id="message"
                                      name="message"
                                      placeholder="<@spring.message 'contacts.form.messagePlaceholder'/>">${(feedbackForm.message)!''}</textarea>

                            <@spring.bind "feedbackForm.message"/>

                            <#list spring.status.errorMessages as error>
                                <span class="field-error">${error}</span>
                            </#list>

                        </label>


                        <button type="submit"
                                class="btn btn--primary btn--block">

                            <@spring.message "contacts.form.submit"/>

                        </button>

                    </form>

                </div>

            </div>

        </div>
    </section>

</@l.main>

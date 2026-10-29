<#import "/spring.ftl" as spring/>
<#import "../layout.ftlh" as l>

<#macro fieldError path>
    <@spring.bind path/>
    <#if spring.status.errorMessages?has_content>
        <span class="field-error">${spring.status.errorMessages?first}</span>
    </#if>
</#macro>

<#if courseId??>
    <#assign pageTitle = "Редактирование курса">
    <#assign formAction = "/admin/courses/" + courseId?c>
<#else>
    <#assign pageTitle = "Новый курс">
    <#assign formAction = "/admin/courses">
</#if>

<@l.main title=pageTitle>
    <link rel="stylesheet" href="/css/admin-courses.css">
    <link rel="stylesheet" href="/css/content.css">
    <link rel="stylesheet" href="/css/format-toolbar.css">

    <section class="section">
        <div class="wrap">
            <div class="courses-head">
                <div>
                    <span class="eyebrow">Администрирование</span>
                    <h1 class="h2">${pageTitle}</h1>
                </div>
                <a href="/admin/courses" class="admin-btn">← К списку курсов</a>
            </div>

            <form method="post" action="${formAction}" class="card admin-form course-form">
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>

                <h2 class="course-form__title">Основное</h2>

                <label class="field">
                    Название курса
                    <input class="input" type="text" name="title" value="${(courseForm.title)!''}">
                    <@fieldError "courseForm.title"/>
                </label>

                <label class="field">
                    Категория
                    <select class="input" name="categoryId">
                        <option value="">Выберите категорию</option>
                        <#list categories as category>
                            <option value="${category.id?c}"
                                    <#if courseForm.categoryId?? && courseForm.categoryId == category.id>selected</#if>>
                                ${category.title}
                            </option>
                        </#list>
                    </select>
                    <@fieldError "courseForm.categoryId"/>
                </label>

                <label class="field">
                    Описание
                    <textarea class="input" name="description" data-format rows="6">${(courseForm.description)!''}</textarea>
                    <@fieldError "courseForm.description"/>
                </label>

                <label class="field">
                    Ссылка на обложку
                    <input class="input" type="text" name="coverUrl" value="${(courseForm.coverUrl)!''}" placeholder="/images/covers/course1.jpg">
                    <@fieldError "courseForm.coverUrl"/>
                </label>

                <div class="course-form__row">
                    <label class="field">
                        Цена
                        <input class="input" type="number" step="0.01" min="0" name="price"
                               value="<#if courseForm.price??>${courseForm.price?c}</#if>">
                        <@fieldError "courseForm.price"/>
                    </label>

                    <label class="field">
                        Валюта
                        <select class="input" name="currency">
                            <#list currencies as currency>
                                <option value="${currency}" <#if (courseForm.currency!'') == currency>selected</#if>>${currency}</option>
                            </#list>
                        </select>
                        <@fieldError "courseForm.currency"/>
                    </label>

                    <label class="field">
                        Срок доступа, дней
                        <input class="input" type="number" min="1" name="accessDurationDays"
                               value="<#if courseForm.accessDurationDays??>${courseForm.accessDurationDays?c}</#if>">
                        <@fieldError "courseForm.accessDurationDays"/>
                    </label>

                    <label class="field">
                        Порядок в каталоге
                        <input class="input" type="number" min="0" name="sortOrder"
                               value="<#if courseForm.sortOrder??>${courseForm.sortOrder?c}</#if>">
                        <@fieldError "courseForm.sortOrder"/>
                    </label>
                </div>

                <h2 class="course-form__title">Страница курса</h2>
                <p class="course-form__hint">В полях со списками каждый пункт пишите с новой строки. Пустое поле — блок на странице курса не показывается.</p>

                <label class="field">
                    Для кого
                    <textarea class="input" name="audience">${(courseForm.audience)!''}</textarea>
                    <@fieldError "courseForm.audience"/>
                </label>

                <label class="field">
                    Какие задачи решает курс
                    <textarea class="input" name="problems">${(courseForm.problems)!''}</textarea>
                    <@fieldError "courseForm.problems"/>
                </label>

                <label class="field">
                    Результаты обучения
                    <textarea class="input" name="results">${(courseForm.results)!''}</textarea>
                    <@fieldError "courseForm.results"/>
                </label>

                <div class="course-form__row">
                    <label class="field">
                        Формат
                        <input class="input" type="text" name="formatInfo" value="${(courseForm.formatInfo)!''}" placeholder="Онлайн, в своём темпе">
                        <@fieldError "courseForm.formatInfo"/>
                    </label>

                    <label class="field">
                        Продолжительность
                        <input class="input" type="text" name="durationInfo" value="${(courseForm.durationInfo)!''}" placeholder="12 недель">
                        <@fieldError "courseForm.durationInfo"/>
                    </label>
                </div>

                <label class="field">
                    Материалы
                    <textarea class="input" name="materialsInfo">${(courseForm.materialsInfo)!''}</textarea>
                    <@fieldError "courseForm.materialsInfo"/>
                </label>

                <label class="field">
                    Кураторское сопровождение
                    <textarea class="input" name="curatorInfo">${(courseForm.curatorInfo)!''}</textarea>
                    <@fieldError "courseForm.curatorInfo"/>
                </label>

                <label class="field">
                    Правила выдачи сертификата
                    <textarea class="input" name="certificateRules">${(courseForm.certificateRules)!''}</textarea>
                    <@fieldError "courseForm.certificateRules"/>
                </label>

                <label class="course-form__check">
                    <input type="checkbox" name="isPublished" value="true" <#if (courseForm.isPublished)!false>checked</#if>>
                    Опубликован (виден в каталоге)
                </label>

                <div class="course-form__buttons">
                    <button type="submit" class="admin-btn">Сохранить</button>
                    <a href="/admin/courses" class="admin-btn">Отмена</a>
                </div>
            </form>
        </div>
    </section>
    <script src="/js/format-toolbar.js"></script>
</@l.main>
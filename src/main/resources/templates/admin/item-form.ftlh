<#import "../layout.ftlh" as l>
<#import "../macros/format.ftlh" as f>
<#import "../macros/admin-form.ftlh" as af>

<#assign isNew = !(item??)>
<@l.main title=isNew?then("Новый учебный элемент", "Редактирование элемента")>
    <link rel="stylesheet" href="/css/admin-structure.css">
    <link rel="stylesheet" href="/css/content.css">
    <link rel="stylesheet" href="/css/format-toolbar.css">
    <section class="section">
        <div class="wrap">
            <#assign course = module.course>
            <nav class="crumbs adm-crumbs">
                <a href="/admin/courses">Курсы</a> /
                <a href="/admin/courses/${course.id?c}/modules">${course.title}</a> /
                <a href="/admin/modules/${module.id?c}/items">${module.title}</a> /
                <#if isNew>Новый элемент<#else>${item.title}</#if>
            </nav>

            <div class="adm-head">
                <div>
                    <span class="eyebrow">Администрирование</span>
                    <h1 class="h2"><#if isNew>Новый учебный элемент<#else>Редактирование элемента</#if></h1>
                </div>
            </div>

            <form method="post"
                  action="<#if isNew>/admin/modules/${module.id?c}/items<#else>/admin/items/${item.id?c}</#if>"
                  class="card">
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>

                <div class="adm-form__grid">
                    <label class="field">
                        Тип
                        <select class="input" name="itemType">
                            <option value="">— выберите тип —</option>
                            <#list itemTypes as type>
                                <option value="${type.name()}"
                                        <#if itemForm.itemType?? && itemForm.itemType == type>selected</#if>>
                                    ${f.ruLabel(type)}
                                </option>
                            </#list>
                        </select>
                        <@af.errors "itemForm.itemType"/>
                    </label>

                    <label class="field">
                        Порядковый номер
                        <input class="input" type="number" name="orderIndex" min="1"
                               value="<#if itemForm.orderIndex??>${itemForm.orderIndex?c}</#if>">
                        <span class="adm-hint">Место в навигации урока внутри модуля.</span>
                        <@af.errors "itemForm.orderIndex"/>
                    </label>

                    <label class="field adm-form__full">
                        Название
                        <input class="input" type="text" name="title" maxlength="255" value="${itemForm.title!''}">
                        <@af.errors "itemForm.title"/>
                    </label>

                    <label class="field adm-form__full">
                        Ссылка на видео
                        <input class="input" type="text" name="videoUrl" maxlength="255" value="${itemForm.videoUrl!''}"
                               placeholder="https://www.youtube.com/embed/...">
                        <span class="adm-hint">
                            Ссылка вида youtube.com/embed/... (в YouTube: «Поделиться» → «Встроить»).
                            Пусто — урок без видео.
                        </span>
                        <@af.errors "itemForm.videoUrl"/>
                    </label>

                    <label class="field adm-form__full">
                        Текст
                        <textarea class="input" name="content" rows="10" data-format>${itemForm.content!''}</textarea>
                        <span class="adm-hint">Абзацы разделяйте пустой строкой. Жирный, список, заголовок и ссылку можно сделать кнопками над полем.</span>
                        <span class="adm-hint" data-hint-for="DIAGNOSTIC" hidden>Для диагностики: каждый вопрос с новой строки, ответы — шкала 0–3.</span>
                    </label>

                    <label class="field adm-form__full">
                        Файл PDF
                        <input class="input" type="text" name="attachmentUrl" maxlength="255"
                               value="${itemForm.attachmentUrl!''}" placeholder="test.pdf">
                        <span class="adm-hint">
                            Имя файла в папке загрузок на сервере. Ученик скачивает его кнопкой в уроке.
                        </span>
                        <@af.errors "itemForm.attachmentUrl"/>
                    </label>

                    <div class="field adm-form__full">
                        <label class="adm-check">
                            <input type="hidden" name="_isMandatory" value="on">
                            <input type="checkbox" name="isMandatory" value="true"
                                   <#if itemForm.isMandatory!false>checked</#if>>
                            Обязательный
                        </label>
                        <span class="adm-hint">Учитывается в проценте прохождения курса.</span>

                        <label class="adm-check">
                            <input type="hidden" name="_isActive" value="on">
                            <input type="checkbox" name="isActive" value="true"
                                   <#if itemForm.isActive!false>checked</#if>>
                            Включён
                        </label>
                        <span class="adm-hint">Выключенный элемент не виден ученику и не считается в прогрессе.</span>
                    </div>
                </div>

                <div class="adm-form__actions">
                    <button type="submit" class="btn btn--primary"><#if isNew>Добавить элемент<#else>Сохранить</#if></button>
                    <a href="/admin/modules/${module.id?c}/items" class="btn btn-secondary">Отмена</a>
                </div>
            </form>
        </div>
    </section>
    <script src="/js/format-toolbar.js"></script>
</@l.main>

<#import "../layout.ftlh" as l>
<#import "../macros/admin-form.ftlh" as af>

<#macro original value>
    <#if value?has_content>
        <details class="adm-original">
            <summary>Русская версия</summary>
            <div class="adm-original__text">${value}</div>
        </details>
    <#else>
        <span class="adm-hint">В русской версии пусто.</span>
    </#if>
</#macro>

<#if kind == "course">
    <#assign heading = "Перевод курса">
    <#assign baseUrl = "/admin/courses/" + course.id?c + "/translations/">
    <#assign originalTitle = course.title>
<#elseif kind == "module">
    <#assign heading = "Перевод модуля">
    <#assign baseUrl = "/admin/modules/" + module.id?c + "/translations/">
    <#assign originalTitle = module.title>
<#else>
    <#assign heading = "Перевод элемента">
    <#assign baseUrl = "/admin/items/" + item.id?c + "/translations/">
    <#assign originalTitle = item.title>
</#if>

<@l.main title=heading>
    <link rel="stylesheet" href="/css/admin-structure.css">
    <link rel="stylesheet" href="/css/content.css">
    <link rel="stylesheet" href="/css/format-toolbar.css">
    <section class="section">
        <div class="wrap">
            <nav class="crumbs adm-crumbs">
                <a href="/admin/courses">Курсы</a> /
                <a href="/admin/courses/${course.id?c}/modules">${course.title}</a> /
                <#if kind == "item">
                    <a href="/admin/modules/${module.id?c}/items">${module.title}</a> /
                    ${item.title} /
                <#elseif kind == "module">
                    ${module.title} /
                </#if>
                ${language.label}
            </nav>

            <div class="adm-head">
                <div>
                    <span class="eyebrow">Администрирование</span>
                    <h1 class="h2">${heading}: ${language.label}</h1>
                    <p class="muted">${originalTitle}</p>
                </div>
                <div class="adm-lang-tabs">
                    <#list languages as lang>
                        <a href="${baseUrl}${lang.code}"
                           class="btn adm-btn <#if lang.code == language.code>btn--primary<#else>btn-secondary</#if>">${lang.label}</a>
                    </#list>
                </div>
            </div>

            <div class="card adm-note">
                <#if kind == "course">
                    Ученики увидят перевод, когда заполнено название и описание (если описание есть в русской версии).
                    До этого показывается русский вариант.
                <#elseif kind == "module">
                    Модуль показывается на этом языке, только когда переведены его название, цель (если она есть
                    в русской версии) и все включённые элементы. Пока чего-то не хватает, ученики видят весь модуль на русском.
                <#else>
                    Элемент переведён, когда заполнены название и текст (если текст есть в русской версии).
                    Модуль появится на этом языке, когда будут переведены все его элементы.
                    Пустые поля видео и PDF берутся из русской версии.
                </#if>
                Можно сохранять частично и дописывать позже.
            </div>

            <form method="post" action="${action}" class="card">
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>

                <div class="adm-form__grid">
                    <label class="field adm-form__full">
                        Название
                        <input class="input" type="text" name="title" maxlength="255" value="${translationForm.title!''}">
                        <@af.errors "translationForm.title"/>
                        <@original value=originalTitle/>
                    </label>

                    <#if kind == "course">
                        <label class="field adm-form__full">
                            Описание
                            <textarea class="input" name="description" rows="8" data-format>${translationForm.description!''}</textarea>
                            <@original value=course.description!''/>
                        </label>
                    <#elseif kind == "module">
                        <label class="field adm-form__full">
                            Цель модуля
                            <textarea class="input" name="goal" rows="3">${translationForm.goal!''}</textarea>
                            <@original value=module.goal!''/>
                        </label>
                    <#else>
                        <label class="field adm-form__full">
                            Ссылка на видео
                            <input class="input" type="text" name="videoUrl" maxlength="255" value="${translationForm.videoUrl!''}"
                                   placeholder="https://www.youtube.com/embed/...">
                            <span class="adm-hint">Пусто — показывается видео из русской версии.</span>
                            <@af.errors "translationForm.videoUrl"/>
                            <@original value=item.videoUrl!''/>
                        </label>

                        <label class="field adm-form__full">
                            Текст
                            <textarea class="input" name="content" rows="10" data-format>${translationForm.content!''}</textarea>
                            <@original value=item.content!''/>
                        </label>

                        <label class="field adm-form__full">
                            Файл PDF
                            <input class="input" type="text" name="attachmentUrl" maxlength="255"
                                   value="${translationForm.attachmentUrl!''}" placeholder="test-ky.pdf">
                            <span class="adm-hint">Имя файла в папке загрузок. Пусто — ученик скачивает файл из русской версии.</span>
                            <@af.errors "translationForm.attachmentUrl"/>
                            <@original value=item.attachmentUrl!''/>
                        </label>
                    </#if>
                </div>

                <div class="adm-form__actions">
                    <button type="submit" class="btn btn--primary">Сохранить перевод</button>
                    <a href="${backUrl}" class="btn btn-secondary">Отмена</a>
                </div>
            </form>

            <form method="post" action="${action}/delete" class="adm-form__delete">
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>
                <button type="submit" class="btn btn-secondary adm-btn">Удалить перевод</button>
            </form>
        </div>
    </section>
    <script src="/js/format-toolbar.js"></script>
</@l.main>

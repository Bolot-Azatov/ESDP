<#macro admin title="" active="">
    <!DOCTYPE html>
    <html lang="ru">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>${title} · Админка · Brain Ecology</title>
        <link rel="stylesheet" href="/css/style.css">
    </head>
    <body>
    <div class="admin-layout">

        <aside class="admin-sidebar">
            <a class="admin-brand" href="/">Brain Ecology</a>
            <p class="admin-sidebar__caption">Администрирование</p>

            <nav class="admin-nav" aria-label="Меню администратора">

                <a href="/admin"
                   class="admin-nav__link<#if active == 'home'> is-active</#if>">
                    Обзор
                </a>

                <a href="/admin/courses"
                   class="admin-nav__link<#if active == 'courses'> is-active</#if>">
                    Курсы
                </a>

                <a href="/admin/users"
                   class="admin-nav__link<#if active == 'users'> is-active</#if>">
                    Пользователи
                </a>

                <a href="/admin/enrollments"
                   class="admin-nav__link<#if active == 'enrollments'> is-active</#if>">
                    Доступы
                </a>

                <a href="/admin/orders"
                   class="admin-nav__link<#if active == 'orders'> is-active</#if>">
                    Заказы
                </a>

                <a href="/admin/feedback"
                   class="admin-nav__link<#if active == 'feedback'> is-active</#if>">
                    Обращения
                </a>

                <a href="/" class="admin-nav__link admin-nav__back">
                    ← На сайт
                </a>

            </nav>
        </aside>

        <main class="admin-main">
            <header class="admin-heading">
                <h1>${title}</h1>
            </header>

            <#nested>
        </main>

    </div>
    </body>
    </html>
</#macro>

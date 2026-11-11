# Макеты нового дизайна Brain Ecology

## Что это за папка

Здесь лежат **макеты** — готовые HTML-страницы, которые показывают, как сайт должен выглядеть после редизайна.

Макет — это «картинка, которую можно потрогать»: кнопки нажимаются, меню открываются, анимации работают,
но **никаких настоящих данных нет**. Курсы, имена, оценки, заказы — всё вписано прямо в HTML для примера.
Формы никуда не отправляются, вход не проверяет пароль, поиск ничего не ищет.

Ваша задача как разработчика — **перенести** эти страницы в настоящий проект: взять из макета разметку (HTML)
и стили (CSS), вставить в шаблоны FreeMarker (`.ftlh`) и подставить вместо примеров настоящие данные из базы.
Как это сделать по шагам — в файле [INTEGRATION.md](INTEGRATION.md).

Важно: папка `maket/` **не подключена** к Spring-приложению. Если вы запустите проект, этих страниц там не будет —
они открываются отдельно (как — ниже).

---

## Как открыть макеты на своём компьютере

Браузер не всегда разрешает странице подгружать соседние файлы (стили, скрипты), если открыть её просто двойным кликом.
Поэтому макеты лучше открывать через **локальный веб-сервер** — маленькую программу, которая «раздаёт» файлы
из папки так, будто это настоящий сайт. Ниже три способа, выберите любой.

### Способ 1. Через Python (самый простой)

Python обычно уже установлен на macOS и Linux. На Windows его можно поставить с [python.org](https://www.python.org/downloads/)
(при установке поставьте галочку «Add Python to PATH»).

1. Откройте **терминал**:
   - macOS: нажмите `Cmd + Пробел`, напишите «Терминал», нажмите Enter;
   - Windows: нажмите `Win`, напишите «PowerShell», нажмите Enter;
   - или откройте вкладку **Terminal** внизу IntelliJ IDEA.
2. Перейдите в папку `maket` проекта. Команда `cd` означает «перейти в папку»:
   ```bash
   cd путь/к/проекту/ESDP/maket
   ```
   Подсказка: можно написать `cd ` (с пробелом) и перетащить папку `maket` мышкой в окно терминала — путь вставится сам.
3. Запустите сервер:
   - macOS / Linux:
     ```bash
     python3 -m http.server 8765
     ```
   - Windows:
     ```powershell
     py -m http.server 8765
     ```
   `8765` — это номер «порта», просто адрес, по которому браузер найдёт сервер. Можно взять любой свободный.
4. Откройте в браузере: **http://localhost:8765/** — это **каталог всех макетов**. С него можно открыть любую страницу.
5. Чтобы остановить сервер, вернитесь в терминал и нажмите `Ctrl + C`.

> ⚠️ Сервер нужно запускать **именно из папки `maket`**, а не из папки отдельной страницы (например, не из `maket/home`).
> Каждая страница берёт общие файлы из соседней папки `assets` по пути `../assets/…`. Если запустить сервер внутри `home`,
> папка `assets` окажется «снаружи», сервер её не отдаст, и страница откроется без стилей.

### Способ 2. Через Node.js

Если у вас установлен Node.js, в папке `maket` выполните:
```bash
npx --yes serve -l 8765
```

### Способ 3. Через IntelliJ IDEA

Откройте файл `maket/index.html` (каталог макетов) в IDEA. В правом верхнем углу редактора появятся иконки браузеров —
нажмите на любую. IDEA сама запустит сервер и откроет страницу.

### Нужен интернет

Библиотека Bootstrap, иконки и шрифт загружаются из интернета (с так называемого **CDN** — сервера, который раздаёт
популярные библиотеки). Без интернета страницы откроются «голыми», без оформления.

---

## Макеты онлайн (автоматический деплой)

Макеты можно смотреть без запуска на своём компьютере: по адресу **https://design-esdp-java30.feoktistov.dev**
(адрес заработает после разовой настройки сервера — см. ниже).

### Как это работает

1. Вы меняете что-то в папке `maket/` и делаете `git push` в ветку **`feature/maket`**.
2. GitHub сам запускает сценарий `.github/workflows/maket-deploy.yml` (такие сценарии называются **GitHub Actions**).
3. Сценарий копирует папку `maket/` на сервер в папку `/opt/maket`. Через 1–2 минуты изменения видны по адресу выше.

Посмотреть, как прошёл деплой: на GitHub откройте репозиторий → вкладка **Actions** → «Deploy design mockups (maket)».
Зелёная галочка — всё хорошо, красный крестик — ошибка (нажмите на запуск, там будет текст ошибки).
Там же есть кнопка **Run workflow** — запустить деплой вручную, без нового коммита.

Важно:
- Деплоится **только при изменениях в папке `maket/`** и только из ветки `feature/maket`. Пуш в эту ветку **не трогает** основной сайт —
  основной деплой (`deploy.yml`) запускается только из ветки `main`.
- Папка `/opt/maket` на сервере перед каждой загрузкой очищается — файлы, удалённые из репозитория, исчезнут и с сервера.
- Файл `robots.txt` запрещает поисковикам индексировать макеты: в документации есть внутренние заметки команды.
  Но сама страница доступна любому, кто знает адрес.

### Разовая настройка сервера (делает тот, у кого есть доступ к серверу)

Сервер должен знать, что поддомен `design-esdp-java30.feoktistov.dev` — это файлы из `/opt/maket`.
В конце каждого деплоя в логах GitHub Actions есть блок «Веб-серверы» — по нему видно, какой веб-сервер стоит на сервере.

**Если nginx** — создать файл `/etc/nginx/sites-available/maket` (или `/etc/nginx/conf.d/maket.conf`):

```nginx
server {
    listen 80;
    server_name design-esdp-java30.feoktistov.dev;

    root /opt/maket;
    index index.html;
    charset utf-8;

    location / {
        try_files $uri $uri/ =404;
    }

    # .md-файлы читает страница документации docs/
    location ~ \.md$ {
        default_type text/plain;
    }

    add_header X-Robots-Tag "noindex, nofollow" always;
}
```

Затем включить сайт, проверить настройки, перезагрузить nginx и выпустить HTTPS-сертификат:

```bash
sudo ln -s /etc/nginx/sites-available/maket /etc/nginx/sites-enabled/maket   # только для варианта с sites-available
sudo nginx -t
sudo systemctl reload nginx
sudo certbot --nginx -d design-esdp-java30.feoktistov.dev
```

**Если Caddy** — добавить в `Caddyfile` (HTTPS Caddy настроит сам):

```
design-esdp-java30.feoktistov.dev {
    root * /opt/maket
    file_server
    header X-Robots-Tag "noindex, nofollow"
}
```

и выполнить `sudo systemctl reload caddy`.

**Если папку `/opt/maket` не получается создать** (в логах деплоя `Permission denied`) — у пользователя, под которым GitHub заходит
на сервер, нет прав на `/opt`. Один раз выполнить на сервере: `sudo mkdir -p /opt/maket && sudo chown <пользователь>: /opt/maket`
(имя пользователя — то же, что в секрете `SERVER_USER`).

---

## С чего начать: каталог макетов

Главная страница макетов — **http://localhost:8765/** (файл `maket/index.html`). На ней все страницы собраны по разделам
карточками: у каждой — название, короткое описание, путь к файлу и пометка, сколько у страницы состояний (вариантов вида).
Карточки с пометкой «новое по ТЗ» — страницы, которых пока нет в проекте.

На каждом макете внизу есть синяя кнопка **«Все макеты»** — она возвращает в каталог.

Эту инструкцию и инструкцию по переносу можно читать прямо в браузере, с оглавлением и галочками:
- **http://localhost:8765/docs/readme.html** — этот файл;
- **http://localhost:8765/docs/integration.html** — как переносить макеты в проект. Галочки у задач можно отмечать — браузер запомнит их
  (только у вас и только в этом браузере).

> Страницы `docs/` не хранят текст сами — они загружают файлы `README.md` и `INTEGRATION.md`. Поэтому текст правьте в `.md`-файлах,
> а страницы обновятся сами. Работает только через локальный сервер (способ 1 или 2): при открытии двойным кликом браузер не даст прочитать файл.

## Список страниц

Тот же список, что в каталоге, — здесь для справки.

### Публичная часть сайта

| Страница | Файл | Адрес |
|---|---|---|
| Главная | `home/index.html` | http://localhost:8765/home/index.html |
| Каталог курсов | `catalog/index.html` | http://localhost:8765/catalog/index.html |
| Страница курса | `course/index.html` | http://localhost:8765/course/index.html |
| Дополнительные продукты (методички, интенсивы, практикумы) | `products/index.html` | http://localhost:8765/products/index.html |
| База знаний (блог) | `blog/index.html` | http://localhost:8765/blog/index.html |
| Статья блога | `blog/article.html` | http://localhost:8765/blog/article.html |
| О школе | `about/index.html` | http://localhost:8765/about/index.html |
| Об эксперте | `expert/index.html` | http://localhost:8765/expert/index.html |
| Для компаний | `corporate/index.html` | http://localhost:8765/corporate/index.html |
| Контакты | `contacts/index.html` | http://localhost:8765/contacts/index.html |
| Публичная оферта | `legal/offer.html` | http://localhost:8765/legal/offer.html |
| Политика конфиденциальности | `legal/privacy.html` | http://localhost:8765/legal/privacy.html |
| Согласие на обработку данных | `legal/personal-data.html` | http://localhost:8765/legal/personal-data.html |
| Ошибка 404 «Страница не найдена» | `errors/404.html` | http://localhost:8765/errors/404.html |
| Ошибка 403 «Доступ запрещён» | `errors/403.html` | http://localhost:8765/errors/403.html |
| Ошибка 500 «Что-то пошло не так» | `errors/500.html` | http://localhost:8765/errors/500.html |

### Вход и регистрация

| Страница | Файл | Адрес |
|---|---|---|
| Вход | `auth/login.html` | http://localhost:8765/auth/login.html |
| Регистрация | `auth/register.html` | http://localhost:8765/auth/register.html |
| Восстановление пароля | `auth/forgot-password.html` | http://localhost:8765/auth/forgot-password.html |
| «Проверьте почту» после восстановления | `auth/forgot-password-sent.html` | http://localhost:8765/auth/forgot-password-sent.html |
| Новый пароль | `auth/reset-password.html` | http://localhost:8765/auth/reset-password.html |
| Ссылка для сброса устарела | `auth/reset-password-invalid.html` | http://localhost:8765/auth/reset-password-invalid.html |
| Подтверждение почты | `auth/verify-email.html` | http://localhost:8765/auth/verify-email.html |
| Результат подтверждения почты | `auth/verify-result.html` | http://localhost:8765/auth/verify-result.html |

### Личный кабинет ученика

| Страница | Файл | Адрес |
|---|---|---|
| Главная кабинета | `cabinet/index.html` | http://localhost:8765/cabinet/index.html |
| Мои курсы | `cabinet/courses.html` | http://localhost:8765/cabinet/courses.html |
| Мой прогресс | `cabinet/progress.html` | http://localhost:8765/cabinet/progress.html |
| Сертификаты | `cabinet/certificates.html` | http://localhost:8765/cabinet/certificates.html |
| Урок | `cabinet/lesson.html` | http://localhost:8765/cabinet/lesson.html |
| Материалы | `cabinet/materials.html` | http://localhost:8765/cabinet/materials.html |
| Мои практики | `cabinet/practices.html` | http://localhost:8765/cabinet/practices.html |
| Мои нейроритуалы | `cabinet/rituals.html` | http://localhost:8765/cabinet/rituals.html |
| Моё состояние | `cabinet/state.html` | http://localhost:8765/cabinet/state.html |
| Нейротренировки | `cabinet/trainings.html` | http://localhost:8765/cabinet/trainings.html |
| Сообщения | `cabinet/messages.html` | http://localhost:8765/cabinet/messages.html |
| Переписка с куратором | `cabinet/thread.html` | http://localhost:8765/cabinet/thread.html |
| Мои покупки | `cabinet/orders.html` | http://localhost:8765/cabinet/orders.html |
| Профиль | `cabinet/profile.html` | http://localhost:8765/cabinet/profile.html |

### Кабинет куратора

| Страница | Файл | Адрес |
|---|---|---|
| Обзор | `curator/index.html` | http://localhost:8765/curator/index.html |
| Мои ученики | `curator/students.html` | http://localhost:8765/curator/students.html |
| Карточка ученика | `curator/student.html` | http://localhost:8765/curator/student.html |
| Задания на проверку | `curator/submissions.html` | http://localhost:8765/curator/submissions.html |
| Проверка задания | `curator/submission.html` | http://localhost:8765/curator/submission.html |
| Вопросы учеников | `curator/questions.html` | http://localhost:8765/curator/questions.html |
| Переписка по вопросу | `curator/question.html` | http://localhost:8765/curator/question.html |

### Админка

| Страница | Файл | Адрес |
|---|---|---|
| Обзор школы | `admin/index.html` | http://localhost:8765/admin/index.html |
| Курсы | `admin/courses.html` | http://localhost:8765/admin/courses.html |
| Редактирование курса | `admin/course-form.html` | http://localhost:8765/admin/course-form.html |
| Модули курса | `admin/modules.html` | http://localhost:8765/admin/modules.html |
| Редактирование модуля | `admin/module-form.html` | http://localhost:8765/admin/module-form.html |
| Элементы (уроки) модуля | `admin/items.html` | http://localhost:8765/admin/items.html |
| Редактирование элемента | `admin/item-form.html` | http://localhost:8765/admin/item-form.html |
| Перевод (KY / EN) | `admin/translation.html` | http://localhost:8765/admin/translation.html |
| Доступы к курсам | `admin/enrollments.html` | http://localhost:8765/admin/enrollments.html |
| Пользователи | `admin/users.html` | http://localhost:8765/admin/users.html |
| Заказы | `admin/orders.html` | http://localhost:8765/admin/orders.html |
| История заказа | `admin/order.html` | http://localhost:8765/admin/order.html |
| Обращения с сайта | `admin/feedback.html` | http://localhost:8765/admin/feedback.html |
| Корпоративные заявки | `admin/corporate.html` | http://localhost:8765/admin/corporate.html |

### Справочник

| Страница | Файл | Адрес |
|---|---|---|
| **Дизайн-система** — все кнопки, поля, карточки, цвета на одной странице | `ui-kit/index.html` | http://localhost:8765/ui-kit/index.html |

Начинайте знакомство с **дизайн-системы**: там каждый элемент подписан — как называется его CSS-класс и в каком файле
лежат его стили. Нажмите на название класса — оно скопируется.

---

## Серый курсивный текст и жёлтая пометка «текст от заказчика»

Часть текстов на сайте ещё не написана — в файлах переводов вместо них стоят заглушки вида «[Текст от заказчика.]».
В макетах такие места выделены **серым курсивом**, а у некоторых заголовков стоит жёлтая пометка
«⏳ текст от заказчика». Так сразу видно, где не хватает настоящего текста. Когда заказчик пришлёт текст,
его нужно вписать в файлы `messages/*.properties`, а не в шаблон.

---

## Тёмная панель «Макет:» внизу экрана

На многих страницах внизу есть тёмная панель с кнопками, например «Макет: Гость · Вошёл · Курс куплен».
Она нужна только **для просмотра макета**: одна и та же страница может выглядеть по-разному
(есть данные или пусто, ошибка в форме или всё хорошо, ученик купил курс или нет).
Панель переключает эти варианты, чтобы вы увидели их все.

На настоящем сайте этой панели **не будет** — вариант выбирает сервер по данным.
Как это сделать в шаблоне — в [INTEGRATION.md](INTEGRATION.md), раздел «Как убрать панель „Макет“».

---

## Если вы что-то поменяли, а в браузере не видно

Браузер **кеширует** файлы — запоминает их, чтобы не скачивать каждый раз. Из-за этого после правки CSS
вы можете видеть старую версию.

- Обновите страницу «жёстко»: **Cmd + Shift + R** (macOS) или **Ctrl + F5** (Windows).
- В макетах к адресу файла добавлен номер версии: `site.css?v=19`. После правки файла увеличьте число
  (`?v=20`) во всех HTML, где он подключён, — тогда браузер точно скачает новый файл.

---

## Как устроена папка

```
maket/
├── index.html        ← каталог всех макетов (начинайте отсюда)
├── robots.txt        ← запрет индексации поисковиками (для онлайн-версии)
├── README.md         ← этот файл
├── INTEGRATION.md    ← как переносить макеты в проект (читать обязательно)
├── docs/             ← страницы, которые показывают README.md и INTEGRATION.md в браузере
├── assets/           ← общее для ВСЕХ страниц
│   ├── site.css      стили: цвета, кнопки, шапка, подвал, формы, таблицы, карточки, анимации
│   ├── common.js     скрипты: шапка при прокрутке, кнопка «наверх», появление блоков,
│   │                 показать/скрыть пароль, панель «Макет»
│   ├── hub.css       стили каталога макетов и страниц документации
│   ├── docs.js       скрипт страниц документации (загружает .md, строит оглавление, запоминает галочки)
│   ├── pages.css     стили информационных страниц (О школе, Эксперт, Для компаний, Контакты, документы, ошибки)
│   └── pages.js      скрипты этих страниц
├── ui-kit/           дизайн-система (справочник элементов)
├── home/             главная
├── catalog/          каталог курсов
├── course/           страница курса
├── products/         дополнительные продукты
├── blog/             база знаний: список статей и статья
├── about/, expert/, corporate/, contacts/   информационные страницы
├── legal/            документы: оферта, политика конфиденциальности, согласие на обработку данных
├── errors/           страницы ошибок 404, 403, 500
├── auth/             вход, регистрация, восстановление пароля, подтверждение почты
├── cabinet/          кабинет ученика (его стили каркаса используют и куратор, и админка)
├── curator/          кабинет куратора
└── admin/            админка
```

В каждой папке страницы — HTML-файлы и, если нужно, свои `.css` и `.js` (например, `catalog/catalog.css`).
Правило простое: **что нужно многим страницам — в `assets/`, что нужно одной — в её папке.**

---

## Если вы делаете новый макет

1. Сначала откройте [дизайн-систему](ui-kit/index.html) — возможно, нужный элемент уже есть. Используйте его классы,
   не придумывайте новые.
2. Создайте папку `maket/<название>/` с файлом `index.html`. Проще всего скопировать похожую страницу и поменять содержимое.
3. Подключите общие файлы: `../assets/site.css` и `../assets/common.js` (посмотрите, как это сделано в любой готовой странице).
4. Тексты берите из `src/main/resources/messages/*_ru.properties`, чтобы они совпадали с сайтом.
5. Никакой логики с данными (поиск, фильтры, сортировка, запросы на сервер) — только вёрстка и визуальные эффекты.
6. Проверьте страницу на ширине телефона (390 px), планшета (768 px) и компьютера (1440 px).
   В Chrome: `F12` → значок телефона слева вверху панели → выберите ширину.
7. Если появился новый общий элемент — добавьте его стили в `assets/site.css` и покажите на странице дизайн-системы.
8. Допишите в [INTEGRATION.md](INTEGRATION.md), что нужно сделать при переносе этой страницы.
9. Добавьте карточку в каталог `maket/index.html`: скопируйте любую карточку `<div class="col-sm-6 col-xl-4 col-xxl-3">…</div>`
   в нужный раздел и поменяйте в ней ссылку, иконку (`bi bi-…`, список иконок — в дизайн-системе), название, описание и путь к файлу.
   Число в меню каталога слева (сколько страниц в разделе) поправьте вручную.
10. Добавьте страницу в таблицу «Список страниц» в этом файле.

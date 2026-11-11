/* Страницы документации: загружают .md-файл, показывают его как HTML,
   строят оглавление, подсвечивают текущий раздел, запоминают отмеченные галочки.
   Какой файл показать — в атрибуте data-md на <article> (например, data-md="../README.md"). */
(function () {
    "use strict";

    const article = document.querySelector("[data-md]");
    const tocLinks = document.getElementById("tocLinks");
    const tocProgress = document.getElementById("tocProgress");
    const progressBar = document.getElementById("docProgress");
    const storeKey = "be-docs-tasks:" + article.dataset.md;

    // Ссылки внутри документов ведут на .md-файлы и на макеты относительно папки maket/.
    // Здесь мы в maket/docs/, поэтому переписываем их.
    function fixLink(href) {
        if (!href || /^(https?:|mailto:|tel:|#)/.test(href)) return href;
        if (/(^|\/)README\.md(#.*)?$/.test(href)) return href.replace(/.*README\.md/, "readme.html");
        if (/(^|\/)INTEGRATION\.md(#.*)?$/.test(href)) return href.replace(/.*INTEGRATION\.md/, "integration.html");
        return "../" + href;
    }

    // Якорь для заголовка: «7.4. Страница курса» → «7-4-страница-курса»
    const used = {};
    function slug(text) {
        let s = text.toLowerCase().replace(/[^\p{L}\p{N}]+/gu, "-").replace(/^-+|-+$/g, "") || "section";
        if (used[s]) s += "-" + (++used[s]); else used[s] = 1;
        return s;
    }

    function loadDone() {
        try { return JSON.parse(localStorage.getItem(storeKey) || "[]"); } catch (e) { return []; }
    }
    function saveDone(list) {
        try { localStorage.setItem(storeKey, JSON.stringify(list)); } catch (e) { /* хранилище недоступно — галочки не запомнятся */ }
    }

    function render(md) {
        article.innerHTML = marked.parse(md, { gfm: true, breaks: false });

        // ссылки
        article.querySelectorAll("a[href]").forEach(a => {
            a.setAttribute("href", fixLink(a.getAttribute("href")));
            if (/^https?:/.test(a.getAttribute("href"))) { a.target = "_blank"; a.rel = "noopener"; }
        });

        // заголовки и оглавление
        const heads = [...article.querySelectorAll("h2, h3")];
        heads.forEach(h => { h.id = slug(h.textContent); });
        tocLinks.innerHTML = heads.map(h => `<a href="#${h.id}" class="lvl-${h.tagName[1]}">${h.textContent}</a>`).join("");

        // галочки задач: включаем, подписываем номером, восстанавливаем из памяти браузера
        const done = new Set(loadDone());
        const boxes = [...article.querySelectorAll('li > input[type="checkbox"]')];
        boxes.forEach((box, i) => {
            const li = box.parentElement;
            li.classList.add("task");
            // весь текст пункта — в один блок, чтобы он переносился как обычный абзац рядом с галочкой
            const body = document.createElement("div");
            body.className = "task__body";
            [...li.childNodes].filter(n => n !== box).forEach(n => body.appendChild(n));
            li.appendChild(body);
            box.disabled = false;
            box.setAttribute("aria-label", "Отметить как сделанное");
            box.checked = done.has(i) || box.checked;
            li.classList.toggle("is-done", box.checked);
            box.addEventListener("change", () => {
                li.classList.toggle("is-done", box.checked);
                if (box.checked) done.add(i); else done.delete(i);
                saveDone([...done]);
                updateTasks();
            });
        });
        function updateTasks() {
            if (!tocProgress || !boxes.length) return;
            const n = boxes.filter(b => b.checked).length;
            tocProgress.innerHTML = `<div class="d-flex justify-content-between small fw-bold text-secondary mb-1"><span>Выполнено</span><span>${n} из ${boxes.length}</span></div><div class="be-progress be-progress--sm"><span class="be-progress__fill" style="width:${n / boxes.length * 100}%"></span></div>`;
        }
        updateTasks();

        // кнопка «Скопировать» у блоков кода
        article.querySelectorAll("pre").forEach(pre => {
            const btn = document.createElement("button");
            btn.type = "button"; btn.className = "copy-code"; btn.textContent = "Скопировать";
            btn.addEventListener("click", () => {
                const text = pre.querySelector("code") ? pre.querySelector("code").innerText : pre.innerText;
                const done = () => { btn.textContent = "Скопировано"; setTimeout(() => { btn.textContent = "Скопировать"; }, 1400); };
                try { navigator.clipboard.writeText(text).then(done, done); } catch (e) { done(); }
            });
            pre.appendChild(btn);
        });

        // подсветка текущего раздела
        const links = [...tocLinks.querySelectorAll("a")];
        const spy = new IntersectionObserver(entries => entries.forEach(e => {
            if (!e.isIntersecting) return;
            links.forEach(l => l.classList.toggle("active", l.getAttribute("href") === "#" + e.target.id));
        }), { rootMargin: "-80px 0px -75% 0px" });
        heads.forEach(h => spy.observe(h));

        // переход по якорю из адреса
        if (location.hash) { const t = document.getElementById(decodeURIComponent(location.hash.slice(1))); if (t) t.scrollIntoView(); }
    }

    // полоска прочитанного
    window.addEventListener("scroll", () => {
        const max = document.documentElement.scrollHeight - window.innerHeight;
        progressBar.style.width = (max > 0 ? window.scrollY / max * 100 : 0) + "%";
    }, { passive: true });

    fetch(article.dataset.md + "?t=" + Date.now())
        .then(r => { if (!r.ok) throw new Error(r.status); return r.text(); })
        .then(render)
        .catch(() => {
            article.innerHTML = `<div class="be-alert be-alert--error"><i class="bi bi-exclamation-circle"></i><span>
                Не получилось загрузить файл <code>${article.dataset.md.replace("../", "")}</code>.
                Скорее всего, страница открыта двойным кликом, а не через локальный сервер — браузер так не разрешает читать файлы.
                Запустите сервер из папки <code>maket</code> (команда <code>python3 -m http.server 8765</code>) и откройте
                <a href="http://localhost:8765/docs/readme.html">http://localhost:8765/docs/readme.html</a>.
                Или откройте файл <code>${article.dataset.md.replace("../", "")}</code> в IntelliJ IDEA — там он тоже красиво показывается.</span></div>`;
        });
})();

/* Общие скрипты макета: шапка, прогресс прокрутки, «наверх», появление, счётчики, наклон карточек */
(function () {
    "use strict";

    const reduceMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    window.BE = { reduceMotion };

    /* ---------- Навбар, прогресс прокрутки, «наверх» ---------- */
    const nav = document.getElementById("mainNav");
    const progress = document.getElementById("scrollProgress");
    const toTop = document.getElementById("toTop");

    function onScroll() {
        const y = window.scrollY;
        const max = document.documentElement.scrollHeight - window.innerHeight;
        if (nav) nav.classList.toggle("is-scrolled", y > 40);
        if (progress) progress.style.width = (max > 0 ? (y / max) * 100 : 0) + "%";
        if (toTop) toTop.classList.toggle("show", y > 600);
    }
    window.addEventListener("scroll", onScroll, { passive: true });
    onScroll();
    if (toTop) toTop.addEventListener("click", () => window.scrollTo({ top: 0, behavior: "smooth" }));

    // Закрывать мобильное меню по клику на пункт
    const menu = document.getElementById("navMenu");
    if (menu) {
        menu.querySelectorAll(".nav-link").forEach(link => link.addEventListener("click", () => {
            if (menu.classList.contains("show")) bootstrap.Collapse.getOrCreateInstance(menu).hide();
        }));
    }

    /* ---------- Появление при прокрутке ---------- */
    const revealObserver = new IntersectionObserver(entries => {
        entries.forEach(e => {
            if (e.isIntersecting) { e.target.classList.add("is-visible"); revealObserver.unobserve(e.target); }
        });
    }, { threshold: 0.12 });
    window.BE.observeReveal = el => revealObserver.observe(el);
    document.querySelectorAll("[data-reveal]").forEach(el => revealObserver.observe(el));

    /* ---------- Счётчики ---------- */
    function animateCount(el) {
        const target = +el.dataset.count;
        if (reduceMotion) { el.textContent = target.toLocaleString("ru-RU"); return; }
        const dur = 1600, start = performance.now();
        const step = now => {
            const p = Math.min((now - start) / dur, 1);
            el.textContent = Math.round(target * (1 - Math.pow(1 - p, 3))).toLocaleString("ru-RU");
            if (p < 1) requestAnimationFrame(step);
        };
        requestAnimationFrame(step);
    }
    const countObserver = new IntersectionObserver(entries => {
        entries.forEach(e => { if (e.isIntersecting) { animateCount(e.target); countObserver.unobserve(e.target); } });
    }, { threshold: 0.6 });
    document.querySelectorAll("[data-count]").forEach(el => countObserver.observe(el));

    /* ---------- 3D-наклон карточек (только мышь) ---------- */
    window.BE.bindTilt = function (root) {
        if (reduceMotion || !window.matchMedia("(hover: hover)").matches) return;
        (root || document).querySelectorAll("[data-tilt]").forEach(card => {
            if (card.dataset.tiltBound) return;
            card.dataset.tiltBound = "1";
            card.addEventListener("mousemove", e => {
                if (card.closest(".is-list")) return;   // в режиме списка не наклоняем
                const r = card.getBoundingClientRect();
                const x = (e.clientX - r.left) / r.width, y = (e.clientY - r.top) / r.height;
                card.style.transform = "perspective(900px) rotateX(" + ((.5 - y) * 5) + "deg) rotateY(" + ((x - .5) * 6) + "deg) translateY(-4px)";
                card.style.setProperty("--mx", x * 100 + "%");
                card.style.setProperty("--my", y * 100 + "%");
            });
            card.addEventListener("mouseleave", () => { card.style.transform = ""; });
        });
    };
    window.BE.bindTilt();

    /* ---------- Показать / скрыть пароль ---------- */
    document.querySelectorAll("[data-pw-toggle]").forEach(btn => btn.addEventListener("click", () => {
        const input = document.getElementById(btn.dataset.pwToggle);
        const show = input.type === "password";
        input.type = show ? "text" : "password";
        btn.innerHTML = show ? '<i class="bi bi-eye-slash"></i>' : '<i class="bi bi-eye"></i>';
        btn.setAttribute("aria-label", show ? "Скрыть пароль" : "Показать пароль");
        input.focus();
    }));

    /* ---------- Шкала надёжности пароля (подсказка, не проверка) ---------- */
    const pwHints = ["Не менее 8 символов", "Слабый пароль", "Средний пароль", "Хороший пароль", "Надёжный пароль"];
    document.querySelectorAll("[data-pw-meter]").forEach(input => {
        const meter = document.getElementById(input.dataset.pwMeter);
        const hint = meter && meter.nextElementSibling && meter.nextElementSibling.classList.contains("pw-hint") ? meter.nextElementSibling : null;
        input.addEventListener("input", () => {
            const v = input.value;
            let level = 0;
            if (v.length > 0) level = 1;
            if (v.length >= 8) level = 2;
            if (v.length >= 8 && /\d/.test(v) && /[a-zа-яё]/i.test(v)) level = 3;
            if (v.length >= 12 && /\d/.test(v) && /[A-ZА-ЯЁ]/.test(v) && /[^\wа-яё]/i.test(v)) level = 4;
            meter.dataset.level = level;
            if (hint) hint.textContent = pwHints[level];
        });
    });

    /* ---------- Переключатель состояний макета (панель «Макет:», удалить при переносе) ----------
       Кнопки: <button data-mock="X">. Разметка описывает состояния атрибутами
       (значение — одно состояние или несколько через пробел):
       data-alert="X"       — сообщение видно в состоянии X
       data-view-state="X"  — блок виден в состоянии X
       data-invalid-on="X"  — поле с ошибкой в состоянии X
       data-error-on="X"    — текст ошибки виден в состоянии X
       Страница может добавить своё поведение через window.BE.onMockState(fn). */
    const mockHooks = [];
    window.BE.onMockState = fn => mockHooks.push(fn);
    const inState = (el, attr, state) => (el.getAttribute(attr) || "").split(" ").includes(state);
    function applyMockState(btn) {
        const state = btn.dataset.mock;
        document.querySelectorAll("[data-mock]").forEach(b => b.classList.toggle("active", b === btn));
        document.querySelectorAll("[data-alert]").forEach(el => el.classList.toggle("d-none", !inState(el, "data-alert", state)));
        document.querySelectorAll("[data-view-state]").forEach(el => el.classList.toggle("is-active", inState(el, "data-view-state", state)));
        document.querySelectorAll("[data-invalid-on]").forEach(el => el.classList.toggle("is-invalid", inState(el, "data-invalid-on", state)));
        document.querySelectorAll("[data-error-on]").forEach(el => el.classList.toggle("d-block", inState(el, "data-error-on", state)));
        mockHooks.forEach(fn => fn(state, btn));
    }
    document.querySelectorAll("[data-mock]").forEach(btn => btn.addEventListener("click", () => applyMockState(btn)));
    // ссылка «Все макеты» в тёмной панели — чтобы вернуться в каталог макетов (maket/index.html)
    const siteCss = document.querySelector('link[href*="assets/site.css"]');
    if (siteCss && !document.body.classList.contains("hub-body")) {
        const hubHref = siteCss.getAttribute("href").split("?")[0].replace("assets/site.css", "index.html");
        let bar = document.querySelector(".mock-switch");
        if (!bar) {
            bar = document.createElement("div");
            bar.className = "mock-switch";
            bar.setAttribute("role", "group");
            bar.setAttribute("aria-label", "Макет");
            document.body.appendChild(bar);
        }
        const hub = document.createElement("a");
        hub.className = "mock-switch__hub";
        hub.href = hubHref;
        hub.innerHTML = '<i class="bi bi-grid"></i> Все макеты';
        bar.prepend(hub);
    }

    // начальное состояние применяем после загрузки скриптов страницы (чтобы их хуки успели подписаться)
    window.addEventListener("DOMContentLoaded", () => {
        const initial = document.querySelector("[data-mock].active");
        if (initial) applyMockState(initial);
    });

    /* ---------- Склонение: 1 модуль, 2 модуля, 5 модулей ---------- */
    window.BE.plural = function (n, one, few, many) {
        const m10 = n % 10, m100 = n % 100;
        if (m10 === 1 && m100 !== 11) return one;
        if (m10 >= 2 && m10 <= 4 && (m100 < 12 || m100 > 14)) return few;
        return many;
    };
})();

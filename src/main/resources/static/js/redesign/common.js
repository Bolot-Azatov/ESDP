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

    /* ---------- Склонение: 1 модуль, 2 модуля, 5 модулей ---------- */
    window.BE.plural = function (n, one, few, many) {
        const m10 = n % 10, m100 = n % 100;
        if (m10 === 1 && m100 !== 11) return one;
        if (m10 >= 2 && m10 <= 4 && (m100 < 12 || m100 > 14)) return few;
        return many;
    };
})();

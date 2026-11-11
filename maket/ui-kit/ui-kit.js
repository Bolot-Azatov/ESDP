/* Дизайн-система: интерактив витрины (копирование, меню разделов, демо-анимации) */
(function () {
    "use strict";

    const reduceMotion = window.BE.reduceMotion;

    /* ---------- Копирование по клику ---------- */
    function copy(text, el) {
        const done = () => {
            el.classList.add("copied");
            const tip = bootstrap.Tooltip.getOrCreateInstance(el, { title: "Скопировано: " + text, trigger: "manual" });
            tip.setContent({ ".tooltip-inner": "Скопировано: " + text });
            tip.show();
            setTimeout(() => { tip.hide(); el.classList.remove("copied"); }, 1200);
        };
        try {
            if (navigator.clipboard && window.isSecureContext) navigator.clipboard.writeText(text).then(done, done);
            else {
                const ta = document.createElement("textarea");
                ta.value = text; ta.style.position = "fixed"; ta.style.opacity = "0";
                document.body.appendChild(ta); ta.select();
                try { document.execCommand("copy"); } catch (e) { /* не поддерживается */ }
                ta.remove(); done();
            }
        } catch (e) { done(); }
    }
    document.addEventListener("click", e => {
        const el = e.target.closest("[data-copy]");
        if (el) { e.preventDefault(); copy(el.dataset.copy, el); }
    });

    /* ---------- Подсказки ---------- */
    document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(el => new bootstrap.Tooltip(el));

    /* ---------- Меню разделов: подсветка текущего ---------- */
    const tocLinks = [...document.querySelectorAll("#kitToc a")];
    const toc = document.getElementById("kitToc");
    const spy = new IntersectionObserver(entries => {
        entries.forEach(e => {
            if (!e.isIntersecting) return;
            tocLinks.forEach(l => {
                const on = l.getAttribute("href") === "#" + e.target.id;
                l.classList.toggle("active", on);
                if (on && window.innerWidth < 992) toc.scrollTo({ left: l.offsetLeft - 12, behavior: reduceMotion ? "auto" : "smooth" });
            });
        });
    }, { rootMargin: "-35% 0px -60% 0px" });
    tocLinks.forEach(l => { const s = document.querySelector(l.getAttribute("href")); if (s) spy.observe(s); });

    /* ---------- Иконки, используемые в макетах ---------- */
    const icons = ["arrow-right", "arrow-up-right", "arrow-left", "arrow-up", "arrow-repeat", "check-lg", "check2", "check-circle", "x-lg",
        "search", "list", "grid", "list-ul", "chevron-down", "chevron-left", "chevron-right", "eye", "eye-slash", "info-circle",
        "exclamation-circle", "exclamation-triangle", "hourglass-split", "clock", "calendar-check", "laptop", "phone", "collection",
        "person", "person-check", "people", "chat-heart", "chat-dots", "envelope", "envelope-paper", "envelope-at", "send", "key",
        "shield-check", "shield-lock", "award", "trophy", "book", "journal-bookmark", "play-btn", "play-circle", "file-earmark-text",
        "folder2-open", "headphones", "puzzle", "clipboard2-pulse", "person-arms-up", "bullseye", "lightbulb", "moon", "moon-stars",
        "activity", "graph-up-arrow", "bar-chart-line", "building", "bag-check", "box-arrow-right", "stars", "diagram-3-fill",
        "house", "heart-pulse", "grid-1x2", "skip-forward", "flower1", "battery-half"];
    const grid = document.getElementById("iconGrid");
    grid.innerHTML = icons.map(n => `<button class="icon-cell" data-copy="bi bi-${n}" title="bi-${n}"><i class="bi bi-${n}"></i><small>${n}</small></button>`).join("");

    /* ---------- Демо: кнопка с загрузкой ---------- */
    document.querySelectorAll("[data-demo-loading]").forEach(btn => btn.addEventListener("click", () => {
        btn.classList.add("is-loading");
        setTimeout(() => btn.classList.remove("is-loading"), 1500);
    }));

    /* ---------- Демо: полосы прогресса заполняются при появлении ---------- */
    const progObs = new IntersectionObserver(entries => entries.forEach(e => {
        if (e.isIntersecting) { e.target.style.width = e.target.dataset.progress + "%"; progObs.unobserve(e.target); }
    }), { threshold: .5 });
    document.querySelectorAll("[data-progress]").forEach(el => progObs.observe(el));

    /* ---------- Демо: переключение вкладок входа ---------- */
    const authTabs = document.getElementById("kitAuthTabs");
    authTabs.querySelectorAll("[data-kit-tab]").forEach(a => a.addEventListener("click", e => {
        e.preventDefault();
        authTabs.dataset.active = a.dataset.kitTab;
        authTabs.querySelectorAll("a").forEach(x => x.toggleAttribute("aria-current", x === a));
    }));

    /* ---------- Демо: шкала ---------- */
    const range = document.getElementById("k10");
    range.addEventListener("input", () => { document.getElementById("k10v").textContent = range.value; });

    /* ---------- Демо: уведомление ---------- */
    document.getElementById("kitToastBtn").addEventListener("click", () => bootstrap.Toast.getOrCreateInstance(document.getElementById("kitToast")).show());

    /* ---------- Демо: повтор анимаций ---------- */
    document.getElementById("replayReveal").addEventListener("click", () => {
        const items = document.querySelectorAll("#revealDemo [data-reveal]");
        items.forEach(el => el.classList.remove("is-visible"));
        setTimeout(() => items.forEach(el => el.classList.add("is-visible")), 400);
    });
    document.getElementById("replayCount").addEventListener("click", () => {
        const el = document.getElementById("kitCounter");
        const target = +el.dataset.count, start = performance.now();
        const step = now => {
            const p = Math.min((now - start) / 1600, 1);
            el.textContent = Math.round(target * (1 - Math.pow(1 - p, 3))).toLocaleString("ru-RU");
            if (p < 1) requestAnimationFrame(step);
        };
        requestAnimationFrame(step);
    });
})();

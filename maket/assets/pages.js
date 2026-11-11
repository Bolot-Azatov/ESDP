/* Информационные страницы: только интерфейсные эффекты макета */
(function () {
    "use strict";

    const reduceMotion = window.BE.reduceMotion;

    /* ---------- Подсказки ---------- */
    document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(el => new bootstrap.Tooltip(el));

    /* ---------- О школе: линия шагов заполняется при прокрутке ---------- */
    const steps = document.querySelector("[data-v-steps]");
    if (steps) {
        const fill = steps.querySelector(".v-steps__fill");
        const items = [...steps.querySelectorAll(".v-step")];
        const update = () => {
            const r = steps.getBoundingClientRect();
            const mid = window.innerHeight * .6;
            const total = r.height - 64;
            const done = Math.max(0, Math.min(total, mid - r.top - 32));
            fill.style.height = done + "px";
            items.forEach(it => {
                const num = it.querySelector(".v-step__num").getBoundingClientRect();
                it.classList.toggle("is-reached", num.top + num.height / 2 < mid);
            });
        };
        window.addEventListener("scroll", update, { passive: true });
        window.addEventListener("resize", update);
        update();
    }

    /* ---------- Карточки ценностей: на сенсорных экранах переворот по нажатию ---------- */
    document.querySelectorAll(".flip").forEach(card => card.addEventListener("click", () => {
        if (window.matchMedia("(hover: none)").matches) card.classList.toggle("is-flipped");
    }));

    /* ---------- Контакты: копирование по кнопке ---------- */
    document.querySelectorAll("[data-copy-text]").forEach(btn => btn.addEventListener("click", e => {
        e.preventDefault();
        const text = btn.dataset.copyText;
        const done = () => {
            const tip = bootstrap.Tooltip.getOrCreateInstance(btn);
            tip.setContent({ ".tooltip-inner": "Скопировано" });
            setTimeout(() => tip.setContent({ ".tooltip-inner": btn.dataset.bsTitle || "Скопировать" }), 1400);
        };
        try {
            if (navigator.clipboard && window.isSecureContext) navigator.clipboard.writeText(text).then(done, done);
            else done();
        } catch (err) { done(); }
    }));

    /* ---------- Формы в макете не отправляются ---------- */
    document.querySelectorAll("form[data-demo-form]").forEach(form => form.addEventListener("submit", e => {
        e.preventDefault();
        const ok = document.querySelector('[data-mock="sent"]');
        if (ok) ok.click();
    }));

    /* ---------- Статья: полоска прочитанного и подсветка оглавления ---------- */
    const article = document.querySelector("[data-article]");
    if (article) {
        const bar = document.getElementById("readProgress");
        const links = [...document.querySelectorAll(".toc a")];
        const onScroll = () => {
            const r = article.getBoundingClientRect();
            const p = Math.min(1, Math.max(0, (window.innerHeight * .3 - r.top) / (r.height - window.innerHeight * .3)));
            bar.style.width = p * 100 + "%";
            let current = null;
            article.querySelectorAll("h2[id]").forEach(h => { if (h.getBoundingClientRect().top < 140) current = h.id; });
            links.forEach(a => a.classList.toggle("active", a.getAttribute("href") === "#" + current));
        };
        window.addEventListener("scroll", onScroll, { passive: true });
        onScroll();
    }

    /* ---------- Страницы ошибок: «нейросеть» на фоне ---------- */
    const canvas = document.getElementById("errorCanvas");
    if (canvas) {
        const ctx = canvas.getContext("2d");
        const box = canvas.parentElement;
        const dpr = Math.min(window.devicePixelRatio || 1, 2);
        let w, h, nodes = [];
        const resize = () => {
            w = box.clientWidth; h = box.clientHeight;
            canvas.width = w * dpr; canvas.height = h * dpr;
            ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
            nodes = Array.from({ length: Math.min(70, Math.floor(w * h / 16000)) }, () => ({
                x: Math.random() * w, y: Math.random() * h, vx: (Math.random() - .5) * .3, vy: (Math.random() - .5) * .3
            }));
        };
        const draw = () => {
            ctx.clearRect(0, 0, w, h);
            nodes.forEach((a, i) => {
                if (!reduceMotion) { a.x += a.vx; a.y += a.vy; if (a.x < 0 || a.x > w) a.vx *= -1; if (a.y < 0 || a.y > h) a.vy *= -1; }
                for (let j = i + 1; j < nodes.length; j++) {
                    const b = nodes[j], d = Math.hypot(a.x - b.x, a.y - b.y);
                    if (d < 130) { ctx.strokeStyle = "rgba(169,198,255," + (1 - d / 130) * .3 + ")"; ctx.beginPath(); ctx.moveTo(a.x, a.y); ctx.lineTo(b.x, b.y); ctx.stroke(); }
                }
                ctx.fillStyle = "rgba(169,198,255,.7)"; ctx.beginPath(); ctx.arc(a.x, a.y, 1.6, 0, Math.PI * 2); ctx.fill();
            });
            if (!reduceMotion) requestAnimationFrame(draw);
        };
        window.addEventListener("resize", resize);
        resize(); draw();
    }
})();

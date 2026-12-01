/* Вход, регистрация, восстановление пароля и подтверждение почты (21–23).
   Формы отправляются на сервер как обычно: здесь только оформление и подсказки. */
(function () {
    "use strict";

    const reduceMotion = window.BE ? window.BE.reduceMotion : false;
    const card = document.querySelector(".auth-card");

    /* ---------- Нейросеть на фоне панели бренда ---------- */
    const canvas = document.getElementById("authCanvas");
    if (canvas) {
        const ctx = canvas.getContext("2d");
        const box = canvas.parentElement;
        const dpr = Math.min(window.devicePixelRatio || 1, 2);
        let w, h, nodes = [];
        const mouse = { x: -9999, y: -9999 };

        function resize() {
            w = box.clientWidth; h = box.clientHeight;
            canvas.width = w * dpr; canvas.height = h * dpr;
            ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
            const count = Math.min(70, Math.floor((w * h) / 14000));
            nodes = Array.from({ length: count }, () => ({
                x: Math.random() * w, y: Math.random() * h,
                vx: (Math.random() - .5) * .3, vy: (Math.random() - .5) * .3, r: Math.random() * 1.6 + .8
            }));
        }
        function draw() {
            ctx.clearRect(0, 0, w, h);
            for (let i = 0; i < nodes.length; i++) {
                const a = nodes[i];
                if (!reduceMotion) {
                    a.x += a.vx; a.y += a.vy;
                    if (a.x < 0 || a.x > w) a.vx *= -1;
                    if (a.y < 0 || a.y > h) a.vy *= -1;
                    const dx = mouse.x - a.x, dy = mouse.y - a.y;
                    if (Math.hypot(dx, dy) < 160) { a.x += dx * .005; a.y += dy * .005; }
                }
                for (let j = i + 1; j < nodes.length; j++) {
                    const b = nodes[j], d = Math.hypot(a.x - b.x, a.y - b.y);
                    if (d < 130) {
                        ctx.strokeStyle = "rgba(169,198,255," + (1 - d / 130) * .3 + ")";
                        ctx.beginPath(); ctx.moveTo(a.x, a.y); ctx.lineTo(b.x, b.y); ctx.stroke();
                    }
                }
                ctx.fillStyle = "rgba(169,198,255,.75)";
                ctx.beginPath(); ctx.arc(a.x, a.y, a.r, 0, Math.PI * 2); ctx.fill();
            }
            if (!reduceMotion) requestAnimationFrame(draw);
        }
        box.addEventListener("mousemove", e => { const r = box.getBoundingClientRect(); mouse.x = e.clientX - r.left; mouse.y = e.clientY - r.top; });
        box.addEventListener("mouseleave", () => { mouse.x = mouse.y = -9999; });
        window.addEventListener("resize", resize);
        resize(); draw();
    }

    /* ---------- Вкладки «Вход / Регистрация»: индикатор переезжает, затем переход ---------- */
    const tabs = document.querySelector(".auth-tabs");
    document.querySelectorAll("[data-tab-link]").forEach(link => link.addEventListener("click", e => {
        if (reduceMotion || !tabs || e.ctrlKey || e.metaKey || e.shiftKey) return;
        e.preventDefault();
        tabs.dataset.active = tabs.dataset.active === "login" ? "register" : "login";
        setTimeout(() => { location.href = link.href; }, 280);
    }));

    /* ---------- Кнопка отправки: показать загрузку, пока сервер отвечает ---------- */
    document.querySelectorAll(".auth-form").forEach(form => form.addEventListener("submit", () => {
        const btn = form.querySelector(".btn-submit");
        if (btn) btn.classList.add("is-loading");
    }));
    // Вернулись кнопкой «Назад»: страница из кэша не должна остаться в состоянии загрузки
    window.addEventListener("pageshow", () => {
        document.querySelectorAll(".btn-submit.is-loading").forEach(btn => btn.classList.remove("is-loading"));
    });

    /* ---------- Ошибка от сервера: встряхнуть карточку один раз ---------- */
    if (card && !reduceMotion && card.querySelector(".auth-alert--error, .is-invalid")) {
        card.classList.add("shake");
    }

    /* ---------- Надёжность пароля: 4 деления под полем ---------- */
    function passwordLevel(value) {
        if (!value) return 0;
        let level = value.length >= 8 ? 1 : 0;
        if (level && /\d/.test(value)) level++;
        if (level && /[a-zа-яё]/.test(value) && /[A-ZА-ЯЁ]/.test(value)) level++;
        if (level && (/[^\wа-яё]/i.test(value) || value.length >= 12)) level++;
        return Math.max(level, 1);
    }
    document.querySelectorAll("[data-pw-meter]").forEach(input => {
        const meter = document.getElementById(input.dataset.pwMeter);
        if (!meter) return;
        const update = () => { meter.dataset.level = passwordLevel(input.value); };
        input.addEventListener("input", update);
        update();
    });

    /* ---------- Повторная отправка письма: обратный отсчёт по данным сервера ---------- */
    const resend = document.querySelector(".btn-resend[data-seconds-left]");
    if (resend) {
        const label = resend.textContent.trim();
        let left = parseInt(resend.dataset.secondsLeft, 10) || 0;
        const render = () => {
            if (left <= 0) { resend.disabled = false; resend.textContent = label; return false; }
            resend.disabled = true;
            resend.textContent = label + " (" + Math.floor(left / 60) + ":" + String(left % 60).padStart(2, "0") + ")";
            return true;
        };
        if (render()) {
            const timer = setInterval(() => { left--; if (!render()) clearInterval(timer); }, 1000);
        }
    }

    /* ---------- Конфетти при успешном подтверждении почты ---------- */
    const host = document.querySelector("[data-confetti]");
    if (host && !reduceMotion) {
        const colors = ["#2F6BEA", "#5B8CF2", "#A9C6FF", "#17663F", "#F5A524"];
        for (let i = 0; i < 26; i++) {
            const c = document.createElement("span");
            c.className = "confetti";
            const angle = Math.random() * Math.PI * 2, dist = 70 + Math.random() * 70;
            c.style.setProperty("--tx", Math.cos(angle) * dist + "px");
            c.style.setProperty("--ty", Math.sin(angle) * dist + "px");
            c.style.setProperty("--rot", (Math.random() * 720 - 360) + "deg");
            c.style.background = colors[i % colors.length];
            c.style.animationDelay = (.6 + Math.random() * .2) + "s";
            host.appendChild(c);
            setTimeout(() => c.remove(), 2200);
        }
    }
})();

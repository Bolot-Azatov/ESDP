/* Вход и регистрация: только интерфейсные эффекты макета */
(function () {
    "use strict";

    const reduceMotion = window.BE.reduceMotion;

    /* ---------- Нейросеть на фоне панели бренда ---------- */
    const canvas = document.getElementById("authCanvas");
    if (canvas) {
        const ctx = canvas.getContext("2d");
        const box = canvas.parentElement;
        const dpr = Math.min(window.devicePixelRatio || 1, 2);
        let w, h, nodes = [], mouse = { x: -9999, y: -9999 };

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

    /* ---------- Вкладки: индикатор переезжает, затем переход на другую страницу ---------- */
    const tabs = document.querySelector(".auth-tabs");
    document.querySelectorAll("[data-tab-link]").forEach(link => link.addEventListener("click", e => {
        if (reduceMotion || !tabs) return;
        e.preventDefault();
        tabs.dataset.active = tabs.dataset.active === "login" ? "register" : "login";
        setTimeout(() => { location.href = link.href; }, 280);
    }));

    /* ---------- Кнопка отправки: состояние загрузки (в макете форма не отправляется) ---------- */
    const form = document.getElementById("authForm");
    if (form) form.addEventListener("submit", e => {
        e.preventDefault();
        const btn = form.querySelector(".btn-submit");
        btn.classList.add("is-loading");
        setTimeout(() => btn.classList.remove("is-loading"), 1400);
    });

    /* ---------- Повторная отправка письма: таймер на кнопке (демо) ---------- */
    let timerId = null;
    function startTimer(seconds) {
        const btn = document.querySelector(".btn-resend");
        if (!btn) return;
        clearInterval(timerId);
        const label = btn.dataset.label || btn.textContent.trim();
        btn.dataset.label = label;
        let left = seconds;
        const render = () => { btn.innerHTML = label + ' через <span class="timer">' + left + "</span> сек."; };
        btn.disabled = true; render();
        timerId = setInterval(() => {
            left--;
            if (left <= 0) { clearInterval(timerId); btn.disabled = false; btn.textContent = label; return; }
            render();
        }, 1000);
    }
    function stopTimer() {
        const btn = document.querySelector(".btn-resend");
        clearInterval(timerId);
        if (btn && btn.dataset.label) { btn.disabled = false; btn.textContent = btn.dataset.label; }
    }

    /* ---------- Конфетти при успешном подтверждении ---------- */
    function confetti(host) {
        if (reduceMotion || !host) return;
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

    /* ---------- Дополнения к переключателю состояний макета (общий — в common.js) ----------
       data-timer="N"  — у кнопки состояния: таймер повторной отправки на N секунд
       data-confetti   — у кнопки состояния: конфетти
       data-shake      — у кнопки состояния: встряхнуть карточку */
    const card = document.querySelector(".auth-card");
    window.BE.onMockState((state, btn) => {
        if (btn.dataset.timer) startTimer(+btn.dataset.timer); else stopTimer();
        if (btn.hasAttribute("data-confetti")) confetti(document.querySelector("[data-view-state].is-active .status-icon"));
        if (btn.hasAttribute("data-shake") && card && !reduceMotion) {
            card.classList.remove("shake"); void card.offsetWidth; card.classList.add("shake");
        }
    });
})();

(function () {
    "use strict";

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

    document.querySelectorAll(".flip").forEach(card => card.addEventListener("click", () => {
        if (window.matchMedia("(hover: none)").matches) card.classList.toggle("is-flipped");
    }));

    // Ticket 26: copy only confirmed values shown in the contacts section.
    document.querySelectorAll("[data-contact-copy]").forEach(button => {
        button.addEventListener("click", async () => {
            const value = button.dataset.copyText;
            if (!value || value.trim().startsWith("[")) return;
            try {
                await navigator.clipboard.writeText(value);
                const original = button.getAttribute("title") || button.dataset.copyLabel;
                button.setAttribute("title", button.dataset.copiedLabel);
                button.setAttribute("aria-label", button.dataset.copiedLabel);
                button.classList.add("copy-done");
                // Show a short visible hint, then restore the original label.
                window.setTimeout(() => {
                    button.setAttribute("title", original);
                    button.setAttribute("aria-label", original);
                    button.classList.remove("copy-done");
                }, 1800);
            } catch (e) {
                // Clipboard may be unavailable over HTTP or blocked by permissions.
                button.setAttribute("title", button.dataset.copyLabel);
            }
        });
    });

    const canvas = document.getElementById("errorCanvas");
    if (canvas) {
        const reduceMotion = window.BE.reduceMotion;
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

/* Интерактив кабинета ученика (редизайн) */
(function () {
    "use strict";

    const reduceMotion = (window.BE && window.BE.reduceMotion) || window.matchMedia("(prefers-reduced-motion: reduce)").matches;

    /* ---------- Подсказки Bootstrap ---------- */
    document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(el => new bootstrap.Tooltip(el));

    /* ---------- Полосы прогресса ---------- */
    const progObs = new IntersectionObserver(entries => entries.forEach(e => {
        if (e.isIntersecting) {
            e.target.style.width = e.target.dataset.progress + "%";
            progObs.unobserve(e.target);
        }
    }), { threshold: .3 });

    function observeProgress() {
        document.querySelectorAll("[data-progress]").forEach(el => progObs.observe(el));
    }
    observeProgress();

    /* ---------- Практики: раскрыть рецензию куратора по клику ---------- */
    document.querySelectorAll("[data-pr-row]").forEach(row => row.addEventListener("click", e => {
        if (e.target.closest("a, button")) return;
        const detail = document.querySelector('[data-pr-detail="' + row.dataset.prRow + '"]');
        if (!detail) return;
        const open = detail.classList.toggle("d-none") === false;
        row.classList.toggle("is-open", open);

        const tag = row.querySelector(".pr-new");
        if (open && tag) {
            tag.remove();
            document.querySelectorAll("[data-feedback-badge]").forEach(b => {
                const n = +b.textContent - 1;
                if (n <= 0) b.remove(); else b.textContent = n;
            });
        }
    }));

    /* ---------- Оценка состояния: заливка шкалы и вывод числа (для 181.3) ---------- */
    document.querySelectorAll("[data-state-range]").forEach(input => {
        const out = document.getElementById(input.id + "Out");
        const paint = () => {
            const min = parseFloat(input.min) || 1;
            const max = parseFloat(input.max) || 10;
            const val = parseFloat(input.value) || min;
            const fill = ((val - min) / (max - min)) * 100;
            input.style.setProperty("--fill", fill + "%");
            if (out && out.textContent !== input.value) {
                out.textContent = input.value;
                out.classList.remove("bump");
                void out.offsetWidth;
                out.classList.add("bump");
            }
        };
        input.addEventListener("input", paint);
        paint();
    });

    /* ---------- Диагностика: валидация и подсветка пропущенных вопросов ---------- */
    const diagForm = document.getElementById("diagForm");
    if (diagForm) {
        diagForm.addEventListener("submit", e => {
            let firstMissing = null;
            diagForm.querySelectorAll("[data-diag-q]").forEach(q => {
                const answered = !!q.querySelector("input:checked");
                q.classList.toggle("is-missing", !answered);
                const msg = q.querySelector("[data-diag-msg]");
                if (msg) msg.classList.toggle("d-block", !answered);
                if (!answered && !firstMissing) firstMissing = q;
            });
            if (firstMissing) {
                e.preventDefault();
                firstMissing.scrollIntoView({ behavior: reduceMotion ? "auto" : "smooth", block: "center" });
            }
        });
        diagForm.addEventListener("change", e => {
            const q = e.target.closest("[data-diag-q]");
            if (q) {
                q.classList.remove("is-missing");
                const msg = q.querySelector("[data-diag-msg]");
                if (msg) msg.classList.remove("d-block");
            }
        });
    }
})();
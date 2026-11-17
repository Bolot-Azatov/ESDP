/* Личный кабинет: только интерфейсные эффекты макета */
(function () {
    "use strict";

    const reduceMotion = window.BE.reduceMotion;

    /* ---------- Подсказки ---------- */
    document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(el => new bootstrap.Tooltip(el));

    /* ---------- Полосы прогресса заполняются при появлении ---------- */
    const progObs = new IntersectionObserver(entries => entries.forEach(e => {
        if (e.isIntersecting) { e.target.style.width = e.target.dataset.progress + "%"; progObs.unobserve(e.target); }
    }), { threshold: .3 });
    function observeProgress() { document.querySelectorAll("[data-progress]").forEach(el => progObs.observe(el)); }
    observeProgress();
    // после смены состояния макета полосы в показанном блоке нужно перезапустить
    window.BE.onMockState(() => setTimeout(observeProgress, 50));

    /* ---------- Практики: раскрыть рецензию по клику на строку ---------- */
    document.querySelectorAll("[data-pr-row]").forEach(row => row.addEventListener("click", e => {
        if (e.target.closest("a, button")) return;
        const detail = document.querySelector('[data-pr-detail="' + row.dataset.prRow + '"]');
        const open = detail.classList.toggle("d-none") === false;
        row.classList.toggle("is-open", open);
        // отметка «новое» снимается, счётчик в меню уменьшается
        const tag = row.querySelector(".pr-new");
        if (open && tag) {
            tag.remove();
            document.querySelectorAll("[data-feedback-badge]").forEach(b => {
                const n = +b.textContent - 1;
                if (n <= 0) b.remove(); else b.textContent = n;
            });
        }
    }));

    /* ---------- Ритуал: «Сделал сегодня» (демо без отправки) ---------- */
    document.querySelectorAll("[data-ritual-form]").forEach(form => form.addEventListener("submit", e => {
        e.preventDefault();
        const card = form.closest("[data-ritual]");
        if (card) {
            const box = card.querySelector("[data-today-box]");
            if (box) { box.classList.remove("is-today"); box.classList.add("is-done"); box.innerHTML = '<i class="bi bi-check-lg"></i>'; }
            const cnt = card.querySelector("[data-ritual-count]");
            if (cnt) cnt.textContent = +cnt.textContent + 1;
        }
        form.closest("[data-ritual-action]").innerHTML = '<span class="done-pill"><i class="bi bi-check-circle-fill"></i> Сегодня выполнено</span>';
    }));

    /* ---------- Главная: «Сделал» в списке «Сегодня» (демо) ---------- */
    document.querySelectorAll("[data-today-done]").forEach(btn => btn.addEventListener("click", () => {
        btn.closest("li").classList.add("is-done");
        btn.remove();
    }));

    /* ---------- Сертификат: «Скопировать ссылку» (демо) ---------- */
    document.querySelectorAll("[data-copy-link]").forEach(btn => btn.addEventListener("click", () => {
        btn.innerHTML = '<i class="bi bi-check2 me-1"></i> Ссылка скопирована';
        setTimeout(() => { btn.innerHTML = '<i class="bi bi-link-45deg me-1"></i> Скопировать ссылку'; }, 1600);
    }));

    /* ---------- Оценка состояния: заливка шкалы и число ---------- */
    document.querySelectorAll("[data-state-range]").forEach(input => {
        const out = document.getElementById(input.id + "Out");
        const paint = () => {
            input.style.setProperty("--fill", ((input.value - input.min) / (input.max - input.min)) * 100 + "%");
            if (out && out.textContent !== input.value) {
                out.textContent = input.value;
                out.classList.remove("bump"); void out.offsetWidth; out.classList.add("bump");
            }
        };
        input.addEventListener("input", paint);
        paint();
    });

    /* ---------- Урок: состояние по ссылке ?type=… (например, из «Нейротренировок») ---------- */
    const type = new URLSearchParams(location.search).get("type");
    if (type) {
        const btn = document.querySelector('[data-mock="' + type + '"]');
        if (btn) { document.querySelectorAll("[data-mock]").forEach(b => b.classList.toggle("active", b === btn)); }
    }
    document.querySelectorAll("[data-goto-state]").forEach(a => a.addEventListener("click", e => {
        e.preventDefault();
        const btn = document.querySelector('[data-mock="' + a.dataset.gotoState + '"]');
        if (btn) btn.click();
    }));
    document.querySelectorAll("[data-goto]").forEach(a => a.addEventListener("click", e => {
        e.preventDefault();
        const btn = document.querySelector('[data-mock="' + a.dataset.goto + '"]');
        if (btn) btn.click();
        document.querySelectorAll(".toc-items a").forEach(x => x.classList.toggle("is-current", x === a));
        const toc = document.getElementById("lessonToc");
        if (toc && toc.classList.contains("show")) bootstrap.Offcanvas.getOrCreateInstance(toc).hide();
        window.scrollTo({ top: 0, behavior: reduceMotion ? "auto" : "smooth" });
    }));

    // подсветка текущего урока в программе следует за выбранным видом урока
    window.BE.onMockState(state => {
        const links = [...document.querySelectorAll(".toc-items a[data-goto]")];
        if (!links.length) return;
        const match = links.find(a => a.dataset.goto === state && !a.classList.contains("is-done"))
            || links.find(a => state.startsWith(a.dataset.goto) || a.dataset.goto.startsWith(state.replace(/Sent|Result$/, "")));
        if (match) links.forEach(a => a.classList.toggle("is-current", a === match));
    });

    /* ---------- Урок: «Завершить урок» (демо) ---------- */
    document.querySelectorAll("[data-complete-btn]").forEach(btn => btn.closest("form").addEventListener("submit", e => {
        e.preventDefault();
        btn.outerHTML = '<span class="done-pill"><i class="bi bi-check-circle-fill"></i> Урок завершён</span>';
    }));

    /* ---------- Диагностика: подсветка неотвеченных вопросов ---------- */
    const diagForm = document.getElementById("diagForm");
    if (diagForm) {
        diagForm.addEventListener("submit", e => {
            e.preventDefault();
            let firstMissing = null;
            diagForm.querySelectorAll("[data-diag-q]").forEach(q => {
                const answered = !!q.querySelector("input:checked");
                q.classList.toggle("is-missing", !answered);
                q.querySelector("[data-diag-msg]").classList.toggle("d-block", !answered);
                if (!answered && !firstMissing) firstMissing = q;
            });
            if (firstMissing) firstMissing.scrollIntoView({ behavior: reduceMotion ? "auto" : "smooth", block: "center" });
            else document.querySelector('[data-mock="diagResult"]').click();
        });
        diagForm.addEventListener("change", e => {
            const q = e.target.closest("[data-diag-q]");
            if (q) { q.classList.remove("is-missing"); q.querySelector("[data-diag-msg]").classList.remove("d-block"); }
        });
    }

    /* ---------- Таблица Шульте (рабочая игра для демонстрации) ---------- */
    const grid = document.getElementById("schulteGrid");
    if (grid) {
        const meta = document.getElementById("schulteMeta"), startBtn = document.getElementById("schulteStart"),
            cancelBtn = document.getElementById("schulteCancel"), done = document.getElementById("schulteDone"),
            nextEl = document.getElementById("schulteNext"), timeEl = document.getElementById("schulteTime"), errEl = document.getElementById("schulteErr");
        let next = 1, errors = 0, started = 0, timer = null;

        function stop() { clearInterval(timer); timer = null; }
        function reset() {
            stop(); grid.classList.add("d-none"); meta.classList.add("d-none");
            cancelBtn.classList.add("d-none"); startBtn.classList.remove("d-none");
        }
        function start() {
            const nums = Array.from({ length: 25 }, (_, i) => i + 1).sort(() => Math.random() - .5);
            grid.innerHTML = nums.map(n => `<button type="button" data-n="${n}">${n}</button>`).join("");
            next = 1; errors = 0; started = performance.now();
            nextEl.textContent = "1"; errEl.textContent = "0"; timeEl.textContent = "0.0 с";
            grid.classList.remove("d-none"); meta.classList.remove("d-none"); done.classList.add("d-none"); done.classList.remove("d-flex");
            startBtn.classList.add("d-none"); cancelBtn.classList.remove("d-none");
            stop();
            timer = setInterval(() => { timeEl.textContent = ((performance.now() - started) / 1000).toFixed(1) + " с"; }, 100);
        }
        grid.addEventListener("click", e => {
            const b = e.target.closest("button[data-n]");
            if (!b || !timer) return;
            if (+b.dataset.n === next) {
                b.classList.add("is-correct");
                next++;
                if (next > 25) {
                    stop(); nextEl.textContent = "✓";
                    done.querySelector("span").textContent = "Готово! " + ((performance.now() - started) / 1000).toFixed(1).replace(".", ",") + " сек, ошибок: " + errors + ". Результат сохранён.";
                    done.classList.remove("d-none"); done.classList.add("d-flex");
                    cancelBtn.classList.add("d-none"); startBtn.classList.remove("d-none");
                } else nextEl.textContent = next;
            } else {
                errors++; errEl.textContent = errors;
                b.classList.remove("is-wrong"); void b.offsetWidth; b.classList.add("is-wrong");
                setTimeout(() => b.classList.remove("is-wrong"), 300);
            }
        });
        startBtn.addEventListener("click", start);
        cancelBtn.addEventListener("click", reset);
        window.BE.onMockState(state => { if (state !== "training") reset(); });
    }
})();

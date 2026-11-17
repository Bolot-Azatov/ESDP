/* Каталог курсов: только интерфейсные эффекты макета (без логики данных) */
(function () {
    "use strict";

    const reduceMotion = window.BE.reduceMotion;

    // Подсказки Bootstrap
    document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(el => new bootstrap.Tooltip(el));

    const grid = document.getElementById("catalogGrid");

    /* ---------- Вид: сетка / список ---------- */
    const viewBtns = document.querySelectorAll("[data-view]");
    function setView(view) {
        grid.classList.toggle("is-list", view === "list");
        viewBtns.forEach(b => b.classList.toggle("active", b.dataset.view === view));
        grid.querySelectorAll(".course-card").forEach(c => { c.style.transform = ""; });
    }
    viewBtns.forEach(b => b.addEventListener("click", () => {
        grid.style.opacity = 0;
        setTimeout(() => { setView(b.dataset.view); grid.style.opacity = 1; }, reduceMotion ? 0 : 180);
    }));

    /* ---------- Подбор курса ---------- */
    const chips = document.querySelectorAll(".goal-chip");
    const pickerEmpty = document.getElementById("pickerEmpty");
    const pickerResult = document.getElementById("pickerResult");
    const matches = [...pickerResult.querySelectorAll(".match")];
    let best = null;

    function updatePicker() {
        const goals = [...chips].filter(c => c.getAttribute("aria-pressed") === "true").map(c => c.dataset.goal);
        document.querySelectorAll(".course-card").forEach(c => c.classList.remove("is-recommended"));
        if (!goals.length) {
            pickerEmpty.classList.remove("d-none"); pickerResult.classList.add("d-none"); best = null; return;
        }
        pickerEmpty.classList.add("d-none"); pickerResult.classList.remove("d-none");

        const scored = matches.map(m => {
            const courseGoals = m.dataset.goals.split(" ");
            return { m, pct: Math.round(goals.filter(g => courseGoals.includes(g)).length / goals.length * 100) };
        });
        const top = Math.max(...scored.map(s => s.pct));
        best = null;
        scored.forEach(({ m, pct }) => {
            m.querySelector(".match__pct").textContent = pct + "%";
            requestAnimationFrame(() => { m.querySelector(".match__bar span").style.width = pct + "%"; });
            const isTop = pct === top && pct > 0;
            m.classList.toggle("is-best", isTop);
            if (isTop) {
                document.getElementById("course-" + m.dataset.course).classList.add("is-recommended");
                if (!best) best = m.dataset.course;
            }
        });
    }

    chips.forEach(c => c.addEventListener("click", () => {
        c.setAttribute("aria-pressed", c.getAttribute("aria-pressed") === "true" ? "false" : "true");
        updatePicker();
    }));

    document.getElementById("pickerGo").addEventListener("click", () => {
        if (!best) return;
        const card = document.getElementById("course-" + best);
        card.scrollIntoView({ behavior: reduceMotion ? "auto" : "smooth", block: "center" });
        card.classList.remove("is-pulse"); void card.offsetWidth; card.classList.add("is-pulse");
    });
})();

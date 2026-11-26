/* Кабинет куратора (24–25): подсказки, полосы прогресса, быстрые фразы рецензии, переписка */
(function () {
    "use strict";

    const reduceMotion = (window.BE && window.BE.reduceMotion) || window.matchMedia("(prefers-reduced-motion: reduce)").matches;

    /* ---------- Подсказки ---------- */
    document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(el => new bootstrap.Tooltip(el));

    /* ---------- Полосы прогресса заполняются при появлении ---------- */
    const progObs = new IntersectionObserver(entries => entries.forEach(e => {
        if (e.isIntersecting) {
            e.target.style.width = e.target.dataset.progress + "%";
            progObs.unobserve(e.target);
        }
    }), { threshold: .3 });
    document.querySelectorAll("[data-progress]").forEach(el => progObs.observe(el));

    /* ---------- Проверка задания ---------- */
    const form = document.getElementById("reviewForm");
    const feedback = document.getElementById("feedback");

    function setFeedbackError(on) {
        if (!feedback) return;
        feedback.classList.toggle("is-invalid", on);
    }

    // Быстрые фразы дописываются в комментарий
    document.querySelectorAll("[data-chip]").forEach(chip => chip.addEventListener("click", () => {
        if (!feedback) return;
        const text = chip.dataset.chip;
        const current = feedback.value.trim();
        feedback.value = current ? current + "\n" + text : text;
        setFeedbackError(false);
        feedback.focus();
        feedback.setSelectionRange(feedback.value.length, feedback.value.length);
    }));

    // «На доработку» без комментария: подсказываем сразу, сервер всё равно проверяет сам
    if (form && feedback) {
        form.addEventListener("submit", e => {
            const decision = e.submitter ? e.submitter.value : "";
            if (decision === "REVISION_NEEDED" && !feedback.value.trim()) {
                e.preventDefault();
                setFeedbackError(true);
                feedback.focus();
            }
        });
        feedback.addEventListener("input", () => {
            if (feedback.value.trim()) setFeedbackError(false);
        });
    }

    /* ---------- Переписка: прокрутка к последнему сообщению ---------- */
    const chat = document.querySelector(".chat");
    if (chat && chat.lastElementChild && chat.children.length > 3) {
        chat.lastElementChild.scrollIntoView({ block: "nearest", behavior: reduceMotion ? "auto" : "smooth" });
    }
})();

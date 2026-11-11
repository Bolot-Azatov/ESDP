/* Кабинет куратора: только интерфейсные эффекты макета */
(function () {
    "use strict";

    const reduceMotion = window.BE.reduceMotion;

    /* ---------- Подсказки ---------- */
    document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(el => new bootstrap.Tooltip(el));

    /* ---------- Полосы прогресса заполняются при появлении ---------- */
    const progObs = new IntersectionObserver(entries => entries.forEach(e => {
        if (e.isIntersecting) { e.target.style.width = e.target.dataset.progress + "%"; progObs.unobserve(e.target); }
    }), { threshold: .3 });
    const observeProgress = () => document.querySelectorAll("[data-progress]").forEach(el => progObs.observe(el));
    observeProgress();
    window.BE.onMockState(() => setTimeout(observeProgress, 50));

    /* ---------- Проверка задания: быстрые фразы ---------- */
    const feedback = document.getElementById("feedback");
    function clearReviewError() {
        if (!feedback) return;
        feedback.classList.remove("is-invalid");
        document.querySelectorAll('[data-error-on="error"]').forEach(el => el.classList.remove("d-block"));
        document.querySelectorAll('[data-alert="error"]').forEach(el => el.classList.add("d-none"));
    }
    document.querySelectorAll("[data-chip]").forEach(chip => chip.addEventListener("click", () => {
        const text = chip.dataset.chip;
        feedback.value = feedback.value.trim() ? feedback.value.trim() + "\n" + text : text;
        clearReviewError();
        feedback.focus();
        feedback.setSelectionRange(feedback.value.length, feedback.value.length);
    }));

    /* ---------- Проверка задания: «На доработку» без комментария — подсказка (демо) ---------- */
    const form = document.getElementById("reviewForm");
    if (form) {
        form.addEventListener("submit", e => {
            e.preventDefault();
            const decision = e.submitter ? e.submitter.value : "";
            if (decision === "REVISION_NEEDED" && !feedback.value.trim()) {
                document.querySelector('[data-mock="error"]').click();
                feedback.focus();
                return;
            }
            location.href = "submissions.html";
        });
        feedback.addEventListener("input", () => { if (feedback.value.trim()) clearReviewError(); });
    }

    /* ---------- Переписка: прокрутка к последнему сообщению ---------- */
    const chat = document.querySelector(".chat");
    if (chat && chat.lastElementChild && !reduceMotion) chat.lastElementChild.scrollIntoView({ block: "nearest" });
})();

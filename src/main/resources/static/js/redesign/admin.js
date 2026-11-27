/* Скрипты админки (редизайн) */
(function () {
    "use strict";

    /* ---------- Подсказки Bootstrap ---------- */
    document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(el => new bootstrap.Tooltip(el));

    /* ---------- Счётчики символов (поля с maxlength) ---------- */
    document.querySelectorAll("[data-count-for]").forEach(counter => {
        const input = document.getElementById(counter.dataset.countFor);
        if (!input || !input.getAttribute("maxlength")) return;
        const max = +input.getAttribute("maxlength");
        const update = () => {
            counter.textContent = input.value.length + " / " + max;
            counter.classList.toggle("is-near", input.value.length > max * 0.9);
        };
        input.addEventListener("input", update);
        update();
    });

    /* ---------- Смена роли: кнопка «OK» появляется после изменения ---------- */
    document.querySelectorAll("[data-role-select]").forEach(sel => {
        const initial = sel.value;
        const btn = sel.parentElement.querySelector("[data-role-save]");
        if (!btn) return;
        sel.addEventListener("change", () => {
            btn.classList.toggle("d-none", sel.value === initial);
        });
    });

    /* ---------- Доступы: срок подставляется из выбранного курса ---------- */
    document.querySelectorAll("[data-days-source]").forEach(sel => sel.addEventListener("change", () => {
        const selected = sel.selectedOptions[0];
        const days = selected ? selected.dataset.days : "";
        const input = document.getElementById("days");
        if (days && input) input.value = days;
    }));

    /* ---------- Выбор типа урока (item-form) ---------- */
    const picker = document.querySelector("[data-type-picker]");
    if (picker) {
        const sync = () => {
            const checked = picker.querySelector("input:checked");
            const type = checked ? checked.value : "";
            document.querySelectorAll("[data-hint-for]").forEach(el => {
                const match = el.getAttribute("data-hint-for") === type;
                el.classList.toggle("d-none", !match);
                el.hidden = !match;
            });
            document.querySelectorAll("[data-hide-for]").forEach(el => {
                const hide = el.getAttribute("data-hide-for") === type;
                el.classList.toggle("d-none", hide);
                el.hidden = hide;
            });
        };
        picker.addEventListener("change", sync);
        sync();
    }

    const freq = document.getElementById("ritualFrequencyPerWeek");
    const freqOut = document.getElementById("freqOut");
    if (freq && freqOut) {
        freq.addEventListener("input", () => { freqOut.textContent = freq.value; });
    }

    /* ---------- Подпись о несохранённых изменениях в save-bar ---------- */
    document.querySelectorAll("[data-dirty-form]").forEach(form => {
        const note = form.querySelector("[data-dirty-note]");
        if (!note) return;
        const dirtyText = note.dataset.dirtyText || "Есть несохранённые изменения";
        const setDirty = () => {
            note.classList.add("is-dirty");
            note.innerHTML = '<i class="bi bi-exclamation-circle"></i> ' + dirtyText;
        };
        form.addEventListener("input", setDirty);
        form.addEventListener("change", setDirty);
    });

    /* ---------- Окно подтверждения с реальной отправкой формы ---------- */
    const modalEl = document.getElementById("confirmModal");
    if (modalEl) {
        let pendingForm = null;
        modalEl.addEventListener("show.bs.modal", e => {
            const trigger = e.relatedTarget;
            if (!trigger) return;
            pendingForm = trigger.dataset.confirmForm
                ? document.getElementById(trigger.dataset.confirmForm)
                : trigger.closest("form");
            const textEl = document.getElementById("confirmText");
            const okEl = document.getElementById("confirmOk");
            if (textEl) textEl.textContent = trigger.dataset.confirmText || "";
            if (okEl) okEl.textContent = trigger.dataset.confirmOk || "Подтвердить";
        });
        const confirmOk = document.getElementById("confirmOk");
        if (confirmOk) {
            confirmOk.addEventListener("click", () => {
                if (pendingForm) {
                    confirmOk.disabled = true;
                    pendingForm.submit();
                }
            });
        }
    }

    /* ---------- Превью загружаемого файла обложки ---------- */
    const coverInput = document.getElementById("coverFile");
    const coverPreview = document.querySelector("[data-cover-preview]");
    if (coverInput && coverPreview) {
        coverInput.addEventListener("change", () => {
            const file = coverInput.files && coverInput.files[0];
            if (!file) return;
            const url = URL.createObjectURL(file);
            coverPreview.innerHTML = '<img src="' + url + '" alt="">';
        });
    }

    /* ---------- Столбчатый график появляется при прокрутке ---------- */
    const charts = document.querySelectorAll("[data-bar-chart]");
    if (charts.length) {
        const chartObs = new IntersectionObserver(entries => entries.forEach(e => {
            if (!e.isIntersecting) return;
            e.target.classList.add("is-visible");
            chartObs.unobserve(e.target);
        }), { threshold: .2 });
        charts.forEach(el => chartObs.observe(el));
    }

})();
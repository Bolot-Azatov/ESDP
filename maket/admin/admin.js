/* Админка: только интерфейсные эффекты макета (формы никуда не отправляются) */
(function () {
    "use strict";

    const reduceMotion = window.BE.reduceMotion;

    /* ---------- Подсказки ---------- */
    document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(el => new bootstrap.Tooltip(el));

    /* ---------- Уведомление ---------- */
    const toastEl = document.getElementById("admToast");
    function toast(text) {
        if (!toastEl || !text) return;
        document.getElementById("admToastText").textContent = text;
        bootstrap.Toast.getOrCreateInstance(toastEl).show();
    }

    /* ---------- Полосы прогресса и столбчатый график появляются при прокрутке ---------- */
    const obs = new IntersectionObserver(entries => entries.forEach(e => {
        if (!e.isIntersecting) return;
        if (e.target.dataset.progress) e.target.style.width = e.target.dataset.progress + "%";
        else e.target.classList.add("is-visible");
        obs.unobserve(e.target);
    }), { threshold: .3 });
    document.querySelectorAll("[data-progress], [data-bar-chart]").forEach(el => obs.observe(el));

    /* ---------- Кнопки действий в таблицах: показать уведомление (демо) ---------- */
    document.addEventListener("click", e => {
        const b = e.target.closest("button[data-toast]");
        if (!b) return;
        e.preventDefault();
        toast(b.dataset.toast);
        if (b.hasAttribute("data-corp-next")) { b.disabled = true; b.innerHTML = '<i class="bi bi-check2 me-1"></i> Готово'; }
        if (b.hasAttribute("data-role-save")) b.classList.add("d-none");
    });

    /* ---------- Переключатели «Включён / Опубликован» ---------- */
    document.querySelectorAll("[data-toggle-row]").forEach(input => input.addEventListener("change", () => {
        const label = input.parentElement.querySelector("[data-toggle-label]");
        if (label) label.textContent = input.checked ? input.dataset.on : input.dataset.off;
        const row = input.closest(".struct-row");
        if (row) row.classList.toggle("is-inactive", !input.checked);
        toast(input.checked ? input.dataset.toastOn : input.dataset.toastOff);
    }));

    /* ---------- Смена роли: кнопка «OK» появляется после выбора ---------- */
    document.querySelectorAll("[data-role-select]").forEach(sel => {
        const initial = sel.value;
        sel.addEventListener("change", () => sel.parentElement.querySelector("[data-role-save]").classList.toggle("d-none", sel.value === initial));
    });

    /* ---------- Порядок модулей и элементов стрелками (демо) ---------- */
    function renumber(list) {
        [...list.querySelectorAll("[data-struct-row]")].forEach((row, i) => {
            const num = row.querySelector("[data-num]");
            if (num) num.textContent = num.textContent.endsWith(".") ? (i + 1) + "." : i + 1;
            row.querySelector('[data-move="up"]').disabled = i === 0;
            row.querySelector('[data-move="down"]').disabled = !row.nextElementSibling;
        });
    }
    document.querySelectorAll("[data-struct-list]").forEach(list => {
        renumber(list);
        list.addEventListener("click", e => {
            const btn = e.target.closest("[data-move]");
            if (!btn) return;
            const row = btn.closest("[data-struct-row]");
            const sibling = btn.dataset.move === "up" ? row.previousElementSibling : row.nextElementSibling;
            if (!sibling) return;
            const first = row.getBoundingClientRect().top;
            if (btn.dataset.move === "up") list.insertBefore(row, sibling); else list.insertBefore(sibling, row);
            renumber(list);
            if (!reduceMotion) {
                const dy = first - row.getBoundingClientRect().top;
                row.animate([{ transform: `translateY(${dy}px)` }, { transform: "none" }], { duration: 300, easing: "cubic-bezier(.22,.8,.24,1)" });
            }
            row.classList.remove("flash"); void row.offsetWidth; row.classList.add("flash");
            toast("Порядок изменён");
        });
    });

    /* ---------- Редактор с панелью форматирования ---------- */
    const escapeHtml = s => s.replace(/[&<>"']/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
    function renderMarkdown(src) {
        // упрощённый предпросмотр для макета; в проекте — ответ сервера POST /admin/markdown/preview
        const inline = t => escapeHtml(t)
            .replace(/\*\*(.+?)\*\*/g, "<b>$1</b>")
            .replace(/\*(.+?)\*/g, "<i>$1</i>")
            .replace(/\[(.+?)\]\((https?:\/\/[^\s)]+)\)/g, '<a href="$2" target="_blank" rel="noopener">$1</a>');
        return src.trim().split(/\n{2,}/).map(block => {
            const lines = block.split("\n");
            if (lines.every(l => /^\s*-\s+/.test(l))) return "<ul>" + lines.map(l => "<li>" + inline(l.replace(/^\s*-\s+/, "")) + "</li>").join("") + "</ul>";
            return lines.map(l => {
                if (/^##\s+/.test(l)) return "<h2>" + inline(l.replace(/^##\s+/, "")) + "</h2>";
                if (/^\s*-\s+/.test(l)) return "<ul><li>" + inline(l.replace(/^\s*-\s+/, "")) + "</li></ul>";
                return "<p>" + inline(l) + "</p>";
            }).join("");
        }).join("") || '<p class="text-secondary">Текст пустой</p>';
    }
    function wrapSelection(ta, before, after, sample) {
        const s = ta.selectionStart, e = ta.selectionEnd;
        const sel = ta.value.slice(s, e) || sample;
        ta.setRangeText(before + sel + after, s, e, "end");
        ta.focus(); ta.dispatchEvent(new Event("input", { bubbles: true }));
    }
    function prefixLines(ta, prefix, sample) {
        const s = ta.selectionStart, e = ta.selectionEnd;
        const sel = ta.value.slice(s, e) || sample;
        ta.setRangeText(sel.split("\n").map(l => prefix + l).join("\n"), s, e, "end");
        ta.focus(); ta.dispatchEvent(new Event("input", { bubbles: true }));
    }
    document.querySelectorAll("[data-md]").forEach(ed => {
        const ta = ed.querySelector("textarea"), preview = ed.querySelector(".md-preview");
        ed.querySelectorAll("[data-md-cmd]").forEach(b => b.addEventListener("click", () => {
            ({
                bold: () => wrapSelection(ta, "**", "**", "жирный текст"),
                italic: () => wrapSelection(ta, "*", "*", "курсив"),
                heading: () => prefixLines(ta, "## ", "Заголовок"),
                list: () => prefixLines(ta, "- ", "пункт списка"),
                link: () => wrapSelection(ta, "[", "](https://)", "текст ссылки")
            })[b.dataset.mdCmd]();
        }));
        ed.querySelectorAll("[data-md-tab]").forEach(t => t.addEventListener("click", () => {
            const isPreview = t.dataset.mdTab === "preview";
            ed.querySelectorAll("[data-md-tab]").forEach(x => x.classList.toggle("active", x === t));
            ed.querySelectorAll("[data-md-cmd]").forEach(x => { x.disabled = isPreview; });
            if (isPreview) preview.innerHTML = renderMarkdown(ta.value);
            ta.classList.toggle("d-none", isPreview);
            preview.classList.toggle("d-none", !isPreview);
        }));
    });

    /* ---------- Счётчик символов (поля с maxlength) ---------- */
    document.querySelectorAll("[data-count-for]").forEach(c => {
        const input = document.getElementById(c.dataset.countFor);
        const max = +input.getAttribute("maxlength");
        const upd = () => { c.textContent = input.value.length + " / " + max; c.classList.toggle("is-near", input.value.length > max * .9); };
        input.addEventListener("input", upd); upd();
    });

    /* ---------- Тип элемента: показать блок ритуала / подсказку диагностики ---------- */
    const picker = document.querySelector("[data-type-picker]");
    if (picker) {
        const sync = () => {
            const type = (picker.querySelector("input:checked") || {}).value;
            document.querySelectorAll("[data-hint-for]").forEach(el => el.classList.toggle("d-none", el.dataset.hintFor !== type));
        };
        picker.addEventListener("change", sync); sync();
    }
    const freq = document.getElementById("ritualFrequencyPerWeek");
    if (freq) freq.addEventListener("input", () => { document.getElementById("freqOut").textContent = freq.value; });

    /* ---------- Доступы: срок подставляется из выбранного курса ---------- */
    document.querySelectorAll("[data-days-source]").forEach(sel => sel.addEventListener("change", () => {
        const days = sel.selectedOptions[0].dataset.days;
        const input = document.getElementById("days");
        if (days && input) { input.value = days; input.classList.remove("flash"); void input.offsetWidth; }
    }));

    /* ---------- Несохранённые изменения в форме ---------- */
    document.querySelectorAll("[data-dirty-form]").forEach(form => {
        const note = form.querySelector("[data-dirty-note]");
        const setDirty = dirty => {
            if (!note) return;
            note.classList.toggle("is-dirty", dirty);
            note.innerHTML = dirty ? '<i class="bi bi-exclamation-circle"></i> Есть несохранённые изменения' : '<i class="bi bi-check2-circle"></i> Все изменения сохранены';
        };
        form.addEventListener("input", () => setDirty(true));
        form.addEventListener("change", () => setDirty(true));
        form.addEventListener("submit", e => { e.preventDefault(); setDirty(false); toast("Сохранено"); });
    });

    /* ---------- Окно подтверждения ---------- */
    const modal = document.getElementById("confirmModal");
    if (modal) {
        let pendingToast = "";
        modal.addEventListener("show.bs.modal", e => {
            const t = e.relatedTarget;
            document.getElementById("confirmText").textContent = t.dataset.confirmText || "Вы уверены?";
            document.getElementById("confirmOk").textContent = t.dataset.confirmOk || "Подтвердить";
            pendingToast = t.dataset.confirmToast || "Готово";
        });
        document.getElementById("confirmOk").addEventListener("click", () => {
            bootstrap.Modal.getInstance(modal).hide();
            toast(pendingToast);
        });
    }
})();

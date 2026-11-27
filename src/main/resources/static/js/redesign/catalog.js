(function () {
    "use strict";

    document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(el => new bootstrap.Tooltip(el));

    const sortForm = document.querySelector("[data-sort-form]");
    if (sortForm) {
        sortForm.querySelector("select").addEventListener("change", () => sortForm.submit());
    }

    const grid = document.getElementById("catalogGrid");
    const viewBtns = document.querySelectorAll("[data-view]");
    if (!grid || !viewBtns.length) return;

    const storageKey = "be.catalog.view";

    function setView(view) {
        grid.classList.toggle("is-list", view === "list");
        viewBtns.forEach(b => b.classList.toggle("active", b.dataset.view === view));
        grid.querySelectorAll(".course-card").forEach(c => { c.style.transform = ""; });
    }

    function readView() {
        try { return localStorage.getItem(storageKey); } catch (e) { return null; }
    }

    function saveView(view) {
        try { localStorage.setItem(storageKey, view); } catch (e) { }
    }

    if (readView() === "list") setView("list");

    const reduceMotion = window.BE && window.BE.reduceMotion;

    viewBtns.forEach(b => b.addEventListener("click", () => {
        saveView(b.dataset.view);
        grid.style.opacity = 0;
        setTimeout(() => { setView(b.dataset.view); grid.style.opacity = 1; }, reduceMotion ? 0 : 180);
    }));
})();

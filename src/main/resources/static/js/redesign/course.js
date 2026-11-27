/* Страница курса: только интерфейсные эффекты макета */
(function () {
    "use strict";

    const reduceMotion = window.BE.reduceMotion;

    /* ---------- Программа: раскрыть / свернуть все ---------- */
    const toggleAll = document.getElementById("toggleAll");
    const panels = [...document.querySelectorAll("#programAcc .accordion-collapse")];
    if (toggleAll) toggleAll.addEventListener("click", () => {
        const anyClosed = panels.some(p => !p.classList.contains("show"));
        panels.forEach(p => bootstrap.Collapse.getOrCreateInstance(p, { toggle: false })[anyClosed ? "show" : "hide"]());
    });
    function updateToggleLabel() {
        if (!toggleAll) return;
        const allOpen = panels.every(p => p.classList.contains("show"));
        toggleAll.innerHTML = allOpen
            ? '<i class="bi bi-arrows-collapse me-1"></i> ' + toggleAll.dataset.collapse
            : '<i class="bi bi-arrows-expand me-1"></i> ' + toggleAll.dataset.expand;
    }
    panels.forEach(p => {
        p.addEventListener("shown.bs.collapse", updateToggleLabel);
        p.addEventListener("hidden.bs.collapse", updateToggleLabel);
    });

    /* ---------- Нижняя панель покупки: показываем, когда карточка ушла с экрана ---------- */
    const buyCard = document.getElementById("buyCard");
    const buyBar = document.getElementById("buyBar");
    const footer = document.querySelector(".footer");
    const tabsBuy = document.getElementById("tabsBuy");
    let cardVisible = true, footerVisible = false;
    function updateBar() {
        const show = !cardVisible && !footerVisible;
        buyBar.classList.toggle("show", show);
        if (tabsBuy) tabsBuy.classList.toggle("show", !cardVisible);
        document.body.classList.toggle("has-buy-bar", show && window.innerWidth < 992);
    }
    if (buyCard && buyBar && footer) {
        new IntersectionObserver(([e]) => { cardVisible = e.isIntersecting; updateBar(); }).observe(buyCard);
        new IntersectionObserver(([e]) => { footerVisible = e.isIntersecting; updateBar(); }).observe(footer);
    }

    /* ---------- Подсветка текущего раздела в меню ---------- */
    const tabLinks = [...document.querySelectorAll("#courseTabs .nav-link")];
    const tabsNav = document.getElementById("courseTabs");
    const spy = new IntersectionObserver(entries => {
        entries.forEach(e => {
            if (!e.isIntersecting) return;
            tabLinks.forEach(l => {
                const on = l.getAttribute("href") === "#" + e.target.id;
                l.classList.toggle("active", on);
                // на мобильных прокручиваем меню к активному пункту
                if (on) tabsNav.scrollTo({ left: l.offsetLeft - 16, behavior: reduceMotion ? "auto" : "smooth" });
            });
        });
    }, { rootMargin: "-40% 0px -55% 0px" });
    tabLinks.forEach(l => { const sec = document.querySelector(l.getAttribute("href")); if (sec) spy.observe(sec); });

})();

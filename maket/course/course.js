/* Страница курса: только интерфейсные эффекты макета */
(function () {
    "use strict";

    const reduceMotion = window.BE.reduceMotion;

    /* ---------- Переключатель состояний карточки покупки (демо макета) ---------- */
    const stateBtns = document.querySelectorAll("[data-mock-state]");
    const buyBtns = document.querySelectorAll("#buyBar .btn, #tabsBuy .btn");
    const buyBarText = { guest: "Войти и купить", user: "Купить курс", access: "Перейти к обучению" };
    stateBtns.forEach(b => b.addEventListener("click", () => {
        const state = b.dataset.mockState;
        stateBtns.forEach(x => x.classList.toggle("active", x === b));
        document.querySelectorAll(".buy-state").forEach(s => s.classList.toggle("is-active", s.dataset.state === state));
        buyBtns.forEach(btn => { btn.textContent = buyBarText[state]; });
    }));

    /* ---------- Программа: раскрыть / свернуть все ---------- */
    const toggleAll = document.getElementById("toggleAll");
    const panels = [...document.querySelectorAll("#programAcc .accordion-collapse")];
    toggleAll.addEventListener("click", () => {
        const anyClosed = panels.some(p => !p.classList.contains("show"));
        panels.forEach(p => bootstrap.Collapse.getOrCreateInstance(p, { toggle: false })[anyClosed ? "show" : "hide"]());
    });
    function updateToggleLabel() {
        const allOpen = panels.every(p => p.classList.contains("show"));
        toggleAll.innerHTML = allOpen
            ? '<i class="bi bi-arrows-collapse me-1"></i> Свернуть все'
            : '<i class="bi bi-arrows-expand me-1"></i> Раскрыть все';
    }
    panels.forEach(p => {
        p.addEventListener("shown.bs.collapse", updateToggleLabel);
        p.addEventListener("hidden.bs.collapse", updateToggleLabel);
    });

    /* ---------- Нижняя панель покупки: показываем, когда карточка ушла с экрана ---------- */
    const buyCard = document.getElementById("buyCard");
    const buyBar = document.getElementById("buyBar");
    const footer = document.querySelector(".footer");
    let cardVisible = true, footerVisible = false;
    function updateBar() {
        const show = !cardVisible && !footerVisible;
        buyBar.classList.toggle("show", show);
        document.getElementById("tabsBuy").classList.toggle("show", !cardVisible);
        document.body.classList.toggle("has-buy-bar", show && window.innerWidth < 992);
    }
    new IntersectionObserver(([e]) => { cardVisible = e.isIntersecting; updateBar(); }).observe(buyCard);
    new IntersectionObserver(([e]) => { footerVisible = e.isIntersecting; updateBar(); }).observe(footer);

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

    /* ---------- Сертификат: наклон за курсором ---------- */
    const cert = document.getElementById("certificate");
    if (cert && !reduceMotion && window.matchMedia("(hover: hover)").matches) {
        cert.addEventListener("mousemove", e => {
            const r = cert.getBoundingClientRect();
            const x = (e.clientX - r.left) / r.width - .5, y = (e.clientY - r.top) / r.height - .5;
            cert.style.transform = `perspective(800px) rotateX(${-y * 10}deg) rotateY(${x * 12}deg)`;
        });
        cert.addEventListener("mouseleave", () => { cert.style.transform = ""; });
    }
})();

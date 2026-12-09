/* Общие скрипты редизайна: навигация, скролл, анимации появления, тултипы и утилиты */
(function () {
    "use strict";

    const reduceMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    window.BE = { reduceMotion };

    /* ---------- Навбар, прогресс прокрутки, кнопка «наверх» ---------- */
    const nav = document.getElementById("mainNav");
    const progress = document.getElementById("scrollProgress");
    const toTop = document.getElementById("toTop");

    function onScroll() {
        const y = window.scrollY;
        const max = document.documentElement.scrollHeight - window.innerHeight;
        if (nav) nav.classList.toggle("is-scrolled", y > 40);
        if (progress) progress.style.width = (max > 0 ? (y / max) * 100 : 0) + "%";
        if (toTop) toTop.classList.toggle("show", y > 600);
    }
    window.addEventListener("scroll", onScroll, { passive: true });
    onScroll();

    if (toTop) {
        toTop.addEventListener("click", () => window.scrollTo({ top: 0, behavior: "smooth" }));
    }

    // Закрывать мобильное меню только при переходе по ссылке, а не при раскрытии dropdown.
    const menu = document.getElementById("navMenu");
    if (menu) {
        menu.querySelectorAll(".nav-link:not(.dropdown-toggle), .dropdown-item").forEach(link => {
            link.addEventListener("click", () => {
                if (menu.classList.contains("show") && window.bootstrap?.Collapse) {
                    bootstrap.Collapse.getOrCreateInstance(menu).hide();
                }
            });
        });
    }

    /* ---------- Появление элементов при прокрутке ---------- */
    const revealObserver = new IntersectionObserver(entries => {
        entries.forEach(e => {
            if (e.isIntersecting) {
                e.target.classList.add("is-visible");
                revealObserver.unobserve(e.target);
            }
        });
    }, { threshold: 0.12 });

    window.BE.observeReveal = el => revealObserver.observe(el);
    document.querySelectorAll("[data-reveal]").forEach(el => revealObserver.observe(el));

    /* ---------- Анимированные счётчики ---------- */
    function animateCount(el) {
        const target = +el.dataset.count;
        if (reduceMotion) { el.textContent = target.toLocaleString("ru-RU"); return; }
        const dur = 1600, start = performance.now();
        const step = now => {
            const p = Math.min((now - start) / dur, 1);
            el.textContent = Math.round(target * (1 - Math.pow(1 - p, 3))).toLocaleString("ru-RU");
            if (p < 1) requestAnimationFrame(step);
        };
        requestAnimationFrame(step);
    }

    const countObserver = new IntersectionObserver(entries => {
        entries.forEach(e => {
            if (e.isIntersecting) {
                animateCount(e.target);
                countObserver.unobserve(e.target);
            }
        });
    }, { threshold: 0.6 });
    document.querySelectorAll("[data-count]").forEach(el => countObserver.observe(el));

    /* ---------- 3D-наклон карточек ---------- */
    window.BE.bindTilt = function (root) {
        if (reduceMotion || !window.matchMedia("(hover: hover)").matches) return;
        (root || document).querySelectorAll("[data-tilt]").forEach(card => {
            if (card.dataset.tiltBound) return;
            card.dataset.tiltBound = "1";
            card.addEventListener("mousemove", e => {
                if (card.closest(".is-list")) return;
                const r = card.getBoundingClientRect();
                const x = (e.clientX - r.left) / r.width, y = (e.clientY - r.top) / r.height;
                card.style.transform = "perspective(900px) rotateX(" + ((.5 - y) * 5) + "deg) rotateY(" + ((x - .5) * 6) + "deg) translateY(-4px)";
                card.style.setProperty("--mx", x * 100 + "%");
                card.style.setProperty("--my", y * 100 + "%");
            });
            card.addEventListener("mouseleave", () => { card.style.transform = ""; });
        });
    };
    window.BE.bindTilt();

    /* ---------- Переключение отображения пароля ---------- */
    document.querySelectorAll("[data-pw-toggle]").forEach(btn => btn.addEventListener("click", () => {
        const input = document.getElementById(btn.dataset.pwToggle);
        if (!input) return;
        const show = input.type === "password";
        input.type = show ? "text" : "password";
        btn.innerHTML = show ? '<i class="bi bi-eye-slash"></i>' : '<i class="bi bi-eye"></i>';
        // Подписи на языке страницы приходят из data-label-show / data-label-hide
        btn.setAttribute("aria-label", show ? (btn.dataset.labelHide || "Скрыть пароль") : (btn.dataset.labelShow || "Показать пароль"));
        input.focus();
    }));

    /* ---------- Сохранение query-параметров при смене языка ---------- */
    document.querySelectorAll(".lang-switch a[data-lang]").forEach(link => {
        const url = new URL(window.location.href);
        url.searchParams.set("lang", link.dataset.lang);
        link.href = url.pathname + url.search + url.hash;
    });

    document.addEventListener("submit", e => {
        const form = e.target;
        if (!form.matches || !form.matches("[data-single-submit]")) return;
        if (form.dataset.sent === "1") { e.preventDefault(); return; }
        if (e.defaultPrevented) return;
        form.dataset.sent = "1";
        setTimeout(() => {
            form.querySelectorAll("button[type=submit], button:not([type]), input[type=submit]").forEach(btn => { btn.disabled = true; });
        }, 0);
    });

    document.addEventListener("change", e => {
        const field = e.target;
        if (!field.matches || !field.matches("[data-auto-submit]") || !field.form) return;
        field.style.pointerEvents = "none";
        field.form.submit();
    });

    document.addEventListener("click", e => {
        if (!e.target.closest) return;
        if (e.target.closest("[data-reload]")) { window.location.reload(); return; }
        if (e.target.closest("[data-print]")) { window.print(); return; }
        const img = e.target.closest("[data-zoomable] img");
        if (img && !img.closest("a") && window.bootstrap) openImage(img);
    });

    let imageModal = null;
    function openImage(img) {
        if (!imageModal) {
            const en = (document.documentElement.lang || "ru").toLowerCase().startsWith("en");
            const el = document.createElement("div");
            el.className = "modal fade image-modal";
            el.tabIndex = -1;
            el.setAttribute("aria-hidden", "true");
            el.innerHTML = '<div class="modal-dialog modal-dialog-centered modal-xl">'
                + '<div class="modal-content">'
                + '<button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>'
                + '<img class="image-modal__img" alt="">'
                + '</div></div>';
            el.querySelector(".btn-close").setAttribute("aria-label", en ? "Close" : "Закрыть");
            document.body.appendChild(el);
            imageModal = { el: el, modal: bootstrap.Modal.getOrCreateInstance(el) };
        }
        const full = imageModal.el.querySelector(".image-modal__img");
        full.src = img.currentSrc || img.src;
        full.alt = img.alt || "";
        imageModal.modal.show();
    }

    window.addEventListener("pageshow", () => {
        document.querySelectorAll("form[data-single-submit]").forEach(form => {
            delete form.dataset.sent;
            form.querySelectorAll("button, input[type=submit]").forEach(btn => { btn.disabled = false; });
        });
    });

    /* ---------- Склонение слов ---------- */
    window.BE.plural = function (n, one, few, many) {
        const m10 = n % 10, m100 = n % 100;
        if (m10 === 1 && m100 !== 11) return one;
        if (m10 >= 2 && m10 <= 4 && (m100 < 12 || m100 > 14)) return few;
        return many;
    };
})();
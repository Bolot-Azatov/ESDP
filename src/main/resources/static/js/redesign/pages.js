(function () {
    "use strict";

    const steps = document.querySelector("[data-v-steps]");
    if (steps) {
        const fill = steps.querySelector(".v-steps__fill");
        const items = [...steps.querySelectorAll(".v-step")];
        const update = () => {
            const r = steps.getBoundingClientRect();
            const mid = window.innerHeight * .6;
            const total = r.height - 64;
            const done = Math.max(0, Math.min(total, mid - r.top - 32));
            fill.style.height = done + "px";
            items.forEach(it => {
                const num = it.querySelector(".v-step__num").getBoundingClientRect();
                it.classList.toggle("is-reached", num.top + num.height / 2 < mid);
            });
        };
        window.addEventListener("scroll", update, { passive: true });
        window.addEventListener("resize", update);
        update();
    }

    document.querySelectorAll(".flip").forEach(card => card.addEventListener("click", () => {
        if (window.matchMedia("(hover: none)").matches) card.classList.toggle("is-flipped");
    }));
})();

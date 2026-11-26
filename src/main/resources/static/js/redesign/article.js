(function () {
    "use strict";

    const article = document.querySelector("[data-article]");
    if (!article) return;

    const toc = document.querySelector("[data-toc]");
    const tocList = document.querySelector("[data-toc-list]");
    const headings = [...article.querySelectorAll("h2")];

    headings.forEach((h, i) => {
        if (!h.id) h.id = "section-" + (i + 1);
        if (tocList) {
            const a = document.createElement("a");
            a.href = "#" + h.id;
            a.textContent = h.textContent;
            tocList.appendChild(a);
        }
    });
    if (toc && headings.length > 1) toc.hidden = false;

    const bar = document.getElementById("readProgress");
    const links = tocList ? [...tocList.querySelectorAll("a")] : [];
    const onScroll = () => {
        const r = article.getBoundingClientRect();
        const p = Math.min(1, Math.max(0, (window.innerHeight * .3 - r.top) / (r.height - window.innerHeight * .3)));
        if (bar) bar.style.width = p * 100 + "%";
        let current = null;
        headings.forEach(h => { if (h.getBoundingClientRect().top < 140) current = h.id; });
        links.forEach(a => a.classList.toggle("active", a.getAttribute("href") === "#" + current));
    };
    window.addEventListener("scroll", onScroll, { passive: true });
    onScroll();
})();

(function () {
    "use strict";

    const reduceMotion = window.BE.reduceMotion;

    /* ---------- Заголовок hero: появление по словам ---------- */
    const title = document.getElementById("heroTitle");
    if (title && !reduceMotion) {
        let i = 0;
        const wrap = node => {
            [...node.childNodes].forEach(child => {
                if (child.nodeType === 3) {
                    const frag = document.createDocumentFragment();
                    child.textContent.split(/(\s+)/).forEach(part => {
                        if (!part.trim()) { frag.appendChild(document.createTextNode(part)); return; }
                        const s = document.createElement("span");
                        s.className = "word";
                        s.style.animationDelay = (0.15 + i++ * 0.09) + "s";
                        s.textContent = part;
                        frag.appendChild(s);
                    });
                    child.replaceWith(frag);
                } else if (child.nodeType === 1 && child.tagName !== "BR") {
                    wrap(child);
                }
            });
        };
        wrap(title);
    }

    /* ---------- Нейросеть на canvas в hero ---------- */
    const canvas = document.getElementById("neuralCanvas");
    if (canvas) {
        const ctx = canvas.getContext("2d");
        const hero = canvas.parentElement;
        let w, h, nodes = [], mouse = { x: -9999, y: -9999 }, running = true;
        const dpr = Math.min(window.devicePixelRatio || 1, 2);

        function resize() {
            w = hero.clientWidth; h = hero.clientHeight;
            canvas.width = w * dpr; canvas.height = h * dpr;
            ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
            const count = Math.min(90, Math.floor((w * h) / 16000));
            nodes = Array.from({ length: count }, () => ({
                x: Math.random() * w, y: Math.random() * h,
                vx: (Math.random() - .5) * .35, vy: (Math.random() - .5) * .35,
                r: Math.random() * 1.8 + .8
            }));
        }

        function draw() {
            ctx.clearRect(0, 0, w, h);
            const linkDist = 140;
            for (let i = 0; i < nodes.length; i++) {
                const a = nodes[i];
                if (!reduceMotion) {
                    a.x += a.vx; a.y += a.vy;
                    if (a.x < 0 || a.x > w) a.vx *= -1;
                    if (a.y < 0 || a.y > h) a.vy *= -1;
                    // лёгкое притяжение к курсору
                    const mdx = mouse.x - a.x, mdy = mouse.y - a.y, md = Math.hypot(mdx, mdy);
                    if (md < 180) { a.x += mdx * .006; a.y += mdy * .006; }
                }
                for (let j = i + 1; j < nodes.length; j++) {
                    const b = nodes[j];
                    const d = Math.hypot(a.x - b.x, a.y - b.y);
                    if (d < linkDist) {
                        ctx.strokeStyle = "rgba(169, 198, 255," + (1 - d / linkDist) * .35 + ")";
                        ctx.lineWidth = 1;
                        ctx.beginPath(); ctx.moveTo(a.x, a.y); ctx.lineTo(b.x, b.y); ctx.stroke();
                    }
                }
                const near = Math.hypot(mouse.x - a.x, mouse.y - a.y) < 180;
                ctx.fillStyle = near ? "rgba(255,255,255,.95)" : "rgba(169,198,255,.7)";
                ctx.beginPath(); ctx.arc(a.x, a.y, near ? a.r + 1 : a.r, 0, Math.PI * 2); ctx.fill();
            }
            if (running && !reduceMotion) requestAnimationFrame(draw);
        }

        hero.addEventListener("mousemove", e => {
            const r = hero.getBoundingClientRect();
            mouse.x = e.clientX - r.left; mouse.y = e.clientY - r.top;
        });
        hero.addEventListener("mouseleave", () => { mouse.x = mouse.y = -9999; });
        window.addEventListener("resize", resize);

        // не тратим CPU, когда hero вне экрана
        new IntersectionObserver(([e]) => {
            const was = running;
            running = e.isIntersecting;
            if (running && !was && !reduceMotion) requestAnimationFrame(draw);
        }).observe(hero);

        resize(); draw();
    }

    /* ---------- Параллакс плашек в hero ---------- */
    const visual = document.getElementById("heroVisual");
    if (visual && !reduceMotion) {
        const floats = visual.querySelectorAll("[data-depth]");
        document.querySelector(".hero").addEventListener("mousemove", e => {
            const cx = (e.clientX / window.innerWidth - .5) * 2;
            const cy = (e.clientY / window.innerHeight - .5) * 2;
            floats.forEach(f => {
                const d = +f.dataset.depth;
                f.style.translate = (cx * d) + "px " + (cy * d) + "px";
            });
        });
    }

    /* ---------- Методология: интерактивный таймлайн ---------- */
    const steps = [
        ["Диагностика", "Тесты и опросники в начале модуля"],
        ["Понимание и обучение", "Видео, тексты и иллюстрации"],
        ["Практика и нейротренировка", "Упражнения и когнитивные тренажёры"],
        ["Нейроритуал", "Регулярные действия и новые привычки"],
        ["Оценка прогресса", "Закрепление и обратная связь куратора"]
    ];
    const stepBtns = document.querySelectorAll(".step-btn");
    const line = document.getElementById("methodLine");
    const mNum = document.getElementById("methodNum");
    const mTitle = document.getElementById("methodTitle");
    const mText = document.getElementById("methodText");
    const mBody = document.getElementById("methodBody");
    const mProg = document.getElementById("methodProgress");
    let current = 0, timer = null, autoplay = true;

    function setStep(i) {
        current = i;
        stepBtns.forEach((b, k) => {
            b.classList.toggle("is-active", k === i);
            b.classList.toggle("is-done", k < i);
        });
        line.style.width = (i / (steps.length - 1)) * 100 + "%";
        mBody.classList.add("is-swapping");
        setTimeout(() => {
            mNum.textContent = String(i + 1).padStart(2, "0");
            mTitle.textContent = steps[i][0];
            mText.textContent = steps[i][1];
            mBody.classList.remove("is-swapping");
        }, 200);
        mProg.classList.remove("run");
        void mProg.offsetWidth;
        if (autoplay && !reduceMotion) mProg.classList.add("run");
    }

    function startAuto() {
        clearInterval(timer);
        if (!autoplay || reduceMotion) return;
        timer = setInterval(() => setStep((current + 1) % steps.length), 5000);
    }

    stepBtns.forEach((b, i) => b.addEventListener("click", () => {
        autoplay = false;          // после ручного выбора автопрокрутку отключаем
        clearInterval(timer);
        setStep(i);
    }));

    const methodBlock = document.getElementById("methodBlock");
    new IntersectionObserver(([e]) => {
        if (e.isIntersecting) { setStep(current); startAuto(); }
        else clearInterval(timer);
    }, { threshold: 0.4 }).observe(methodBlock);
    setStep(0);

    /* ---------- Форма: валидация Bootstrap + тост ---------- */
    const form = document.getElementById("corpForm");
    form.addEventListener("submit", e => {
        e.preventDefault();
        if (!form.checkValidity()) { form.classList.add("was-validated"); return; }
        form.classList.remove("was-validated");
        form.reset();
        bootstrap.Toast.getOrCreateInstance(document.getElementById("corpToast")).show();
    });
})();

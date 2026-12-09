(function () {
    const startBtn = document.getElementById('schulte-start-btn');
    const resetBtn = document.getElementById('schulte-reset-btn');
    const board = document.getElementById('schulte-board');
    const grid = document.getElementById('schulte-grid');
    const targetDisplay = document.getElementById('schulte-target');
    const timerDisplay = document.getElementById('schulte-timer');
    const secondsLabel = timerDisplay ? (timerDisplay.dataset.secondsLabel || 's') : 's';
    const mistakesDisplay = document.getElementById('schulte-mistakes-text');
    const form = document.getElementById('schulte-form');
    const inputTimeMs = document.getElementById('schulte-time-ms');
    const inputMistakes = document.getElementById('schulte-mistakes');

    if (!grid || !startBtn) {
        return;
    }

    let nextExpected = 1;
    let mistakes = 0;
    let startTime = null;
    let timerInterval = null;
    let running = false;

    function shuffle(array) {
        for (let i = array.length - 1; i > 0; i--) {
            const j = Math.floor(Math.random() * (i + 1));
            const temp = array[i];
            array[i] = array[j];
            array[j] = temp;
        }
        return array;
    }

    function renderGrid() {
        grid.innerHTML = '';
        const numbers = [];
        for (let i = 1; i <= 25; i++) {
            numbers.push(i);
        }
        shuffle(numbers);

        for (let i = 0; i < numbers.length; i++) {
            const num = numbers[i];
            const btn = document.createElement('button');
            btn.type = 'button';
            btn.className = 'schulte-cell';
            btn.textContent = num;
            btn.dataset.number = num;

            btn.addEventListener('click', function () {
                handleCellClick(btn, num);
            });

            grid.appendChild(btn);
        }
    }

    function handleCellClick(btn, num) {
        if (!running) {
            return;
        }

        if (num === nextExpected) {
            btn.classList.add('is-correct');
            nextExpected++;
            if (nextExpected <= 25) {
                targetDisplay.textContent = nextExpected;
            } else {
                finishGame();
            }
        } else {
            if (!btn.classList.contains('is-correct')) {
                mistakes++;
                mistakesDisplay.textContent = mistakes;
                btn.classList.add('is-wrong');
                setTimeout(function () {
                    btn.classList.remove('is-wrong');
                }, 250);
            }
        }
    }

    function startTimer() {
        startTime = Date.now();
        timerInterval = setInterval(function () {
            const elapsedMs = Date.now() - startTime;
            const sec = (elapsedMs / 1000).toFixed(1);
            timerDisplay.textContent = sec + ' ' + secondsLabel;
        }, 100);
    }

    function finishGame() {
        running = false;
        clearInterval(timerInterval);
        const totalTimeMs = Date.now() - startTime;

        inputTimeMs.value = totalTimeMs;
        inputMistakes.value = mistakes;

        targetDisplay.textContent = '✓';
        board.classList.add('is-finished');

        setTimeout(function () {
            form.submit();
        }, 500);
    }

    startBtn.addEventListener('click', function () {
        nextExpected = 1;
        mistakes = 0;
        targetDisplay.textContent = '1';
        mistakesDisplay.textContent = '0';
        timerDisplay.textContent = '0.0 ' + secondsLabel;
        running = true;

        renderGrid();
        board.style.display = 'flex';
        startBtn.style.display = 'none';
        resetBtn.style.display = 'inline-block';
        startTimer();
    });

    resetBtn.addEventListener('click', function () {
        clearInterval(timerInterval);
        running = false;
        startBtn.style.display = 'inline-block';
        resetBtn.style.display = 'none';
        board.style.display = 'none';
    });
})();
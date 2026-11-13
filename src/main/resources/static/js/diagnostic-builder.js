(function () {
    var builder = document.querySelector('[data-diag-builder]');
    if (!builder) {
        return;
    }

    var list = builder.querySelector('[data-diag-questions]');
    var questionTemplate = builder.querySelector('[data-diag-question-template]');
    var optionTemplate = builder.querySelector('[data-diag-option-template]');

    function levelOf(score, max) {
        if (max <= 0) {
            return 0;
        }
        var percent = Math.floor(score * 100 / max);
        if (percent <= 33) {
            return 0;
        }
        return percent <= 66 ? 1 : 2;
    }

    function range(from, to) {
        return to >= from ? from + '–' + to : '—';
    }

    function fromTemplate(template) {
        return template.content.firstElementChild.cloneNode(true);
    }

    function refresh() {
        var total = 0;
        var questions = list.querySelectorAll('[data-diag-question]');

        questions.forEach(function (question, qi) {
            var prefix = 'diagnosticQuestions[' + qi + ']';
            question.querySelector('[data-diag-number]').textContent = builder.dataset.questionLabel.replace('{0}', qi + 1);
            question.querySelector('[data-field="question"]').name = prefix + '.text';

            var max = null;
            var options = question.querySelectorAll('[data-diag-option]');
            options.forEach(function (option, oi) {
                var scoreInput = option.querySelector('[data-field="score"]');
                option.querySelector('[data-field="text"]').name = prefix + '.options[' + oi + '].text';
                scoreInput.name = prefix + '.options[' + oi + '].score';

                var score = parseInt(scoreInput.value, 10);
                if (!isNaN(score)) {
                    max = max === null ? score : Math.max(max, score);
                }
            });

            question.querySelector('[data-diag-question-max]').textContent =
                builder.dataset.questionMax.replace('{0}', max === null ? 0 : max);
            question.querySelector('[data-diag-no-options]').hidden = options.length > 0;
            if (max !== null) {
                total += max;
            }
        });

        var lowTo = -1;
        var moderateTo = -1;
        for (var score = 0; score <= total; score++) {
            var level = levelOf(score, total);
            if (level === 0) {
                lowTo = score;
            }
            if (level < 2) {
                moderateTo = score;
            }
        }

        builder.querySelector('[data-diag-count]').textContent = questions.length;
        builder.querySelector('[data-diag-max]').textContent = total;
        builder.querySelector('[data-diag-low]').textContent = range(0, lowTo);
        builder.querySelector('[data-diag-moderate]').textContent = range(lowTo + 1, moderateTo);
        builder.querySelector('[data-diag-high]').textContent = range(moderateTo + 1, total);
        builder.querySelector('[data-diag-empty]').hidden = questions.length > 0;
    }

    builder.addEventListener('click', function (event) {
        var target = event.target;

        if (target.closest('[data-diag-add-question]')) {
            var question = fromTemplate(questionTemplate);
            list.appendChild(question);
            refresh();
            question.querySelector('[data-field="question"]').focus();
        } else if (target.closest('[data-diag-add-option]')) {
            var options = target.closest('[data-diag-question]').querySelector('[data-diag-options]');
            var option = fromTemplate(optionTemplate);
            option.querySelector('[data-field="score"]').value = options.children.length;
            options.appendChild(option);
            refresh();
            option.querySelector('[data-field="text"]').focus();
        } else if (target.closest('[data-diag-remove-option]')) {
            target.closest('[data-diag-option]').remove();
            refresh();
        } else if (target.closest('[data-diag-remove-question]')) {
            target.closest('[data-diag-question]').remove();
            refresh();
        }
    });

    builder.addEventListener('input', refresh);
    refresh();
})();

// 119.2 Панель форматирования над textarea с атрибутом data-format
(function () {

    var text = (document.currentScript && document.currentScript.dataset) || {};

    function t(key, fallback) {
        return text[key] || fallback;
    }

    // Обернуть выделенный текст: **жирный**, *курсив*
    function wrap(area, before, after, placeholder) {
        var start = area.selectionStart;
        var end = area.selectionEnd;
        var selected = area.value.substring(start, end) || placeholder;
        area.setRangeText(before + selected + after, start, end, 'end');
        area.selectionStart = start + before.length;
        area.selectionEnd = start + before.length + selected.length;
        area.focus();
    }

    // Добавить префикс в начало каждой выделенной строки: "## ", "- "
    function prefixLines(area, prefix, placeholder) {
        var value = area.value;
        var start = value.lastIndexOf('\n', area.selectionStart - 1) + 1;
        var end = area.selectionEnd;
        var selected = value.substring(start, end) || placeholder;
        var result = selected.split('\n').map(function (line) {
            return line.indexOf(prefix) === 0 ? line : prefix + line;
        }).join('\n');
        area.setRangeText(result, start, end, 'end');
        area.focus();
    }

    function link(area) {
        var url = prompt(t('linkPrompt', 'Адрес ссылки (https://...)'), 'https://');
        if (!url) {
            return;
        }
        wrap(area, '[', '](' + url + ')', t('linkSample', 'текст ссылки'));
    }

    function preview(area, box) {
        if (!box.hidden) {
            box.hidden = true;
            return;
        }
        var form = area.closest('form');
        var csrf = form ? form.querySelector('input[type=hidden][name^="_csrf"]') : null;
        var body = new URLSearchParams();
        body.append('text', area.value);
        if (csrf) {
            body.append(csrf.name, csrf.value);
        }
        fetch('/admin/markdown/preview', { method: 'POST', body: body })
            .then(function (response) { return response.text(); })
            .then(function (html) {
                box.innerHTML = html || '<p class="fmt-preview__empty">' + t('previewEmpty', 'Текст пустой') + '</p>';
                box.hidden = false;
            })
            .catch(function () {
                box.textContent = t('previewError', 'Не удалось показать предпросмотр');
                box.hidden = false;
            });
    }

    function button(label, title, onClick) {
        var b = document.createElement('button');
        b.type = 'button';
        b.className = 'fmt-bar__btn';
        b.textContent = label;
        b.title = title;
        b.addEventListener('click', onClick);
        return b;
    }

    document.querySelectorAll('textarea[data-format]').forEach(function (area, index) {
        // textarea лежит внутри label: привязываем label к самому полю,
        // иначе клик по подписи нажимал бы первую кнопку панели
        if (!area.id) {
            area.id = 'fmt-area-' + index;
        }
        var label = area.closest('label');
        if (label) {
            label.htmlFor = area.id;
        }

        var bar = document.createElement('div');
        bar.className = 'fmt-bar';
        var box = document.createElement('div');
        box.className = 'fmt-preview content';
        box.hidden = true;

        bar.append(
            button(t('bold', 'Ж'), t('boldTitle', 'Жирный'), function () { wrap(area, '**', '**', t('boldSample', 'жирный текст')); }),
            button(t('italic', 'К'), t('italicTitle', 'Курсив'), function () { wrap(area, '*', '*', t('italicSample', 'курсив')); }),
            button(t('heading', 'Заголовок'), t('heading', 'Заголовок'), function () { prefixLines(area, '## ', t('headingSample', 'Заголовок')); }),
            button(t('list', 'Список'), t('list', 'Список'), function () { prefixLines(area, '- ', t('listSample', 'пункт списка')); }),
            button(t('link', 'Ссылка'), t('link', 'Ссылка'), function () { link(area); }),
            button(t('preview', 'Предпросмотр'), t('previewTitle', 'Показать, как будет на сайте'), function () { preview(area, box); })
        );

        area.before(bar);
        area.after(box);
    });

    // Подсказка, которая видна только для выбранного типа элемента
    document.querySelectorAll('select[name="itemType"]').forEach(function (select) {
        var hints = select.form.querySelectorAll('[data-hint-for]');
        var hiddenFor = select.form.querySelectorAll('[data-hide-for]');
        function update() {
            hints.forEach(function (hint) {
                hint.hidden = hint.getAttribute('data-hint-for') !== select.value;
            });
            hiddenFor.forEach(function (field) {
                field.hidden = field.getAttribute('data-hide-for') === select.value;
            });
        }
        select.addEventListener('change', update);
        update();
    });
})();

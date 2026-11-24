(function () {

    // Подсказка под редактором (175.3): текст приходит из файлов переводов через data-hint
    var hint = (document.currentScript && document.currentScript.dataset.hint) || '';

    function cleanMarkdown(markdown) {
        return markdown.replace(/<br\s*\/?>/gi, '');
    }

    function editorLanguage() {
        var lang = document.documentElement.lang || 'ru';
        if (lang.indexOf('en') === 0) {
            return 'en-US';
        }
        return 'ru-RU';
    }

    document.querySelectorAll('textarea[data-format]').forEach(function (area, index) {
        if (!area.id) {
            area.id = 'fmt-area-' + index;
        }
        var label = area.closest('label');
        if (label) {
            label.htmlFor = area.id;
        }

        var box = document.createElement('div');
        box.className = 'fmt-editor';
        area.after(box);
        area.hidden = true;

        if (hint) {
            var note = document.createElement('p');
            note.className = 'fmt-hint';
            note.textContent = hint;
            box.after(note);
        }

        var minHeight = '200px';
        if (area.rows > 8) {
            minHeight = '320px';
        }

        var editor = new toastui.Editor({
            el: box,
            initialEditType: 'wysiwyg',
            hideModeSwitch: true,
            initialValue: area.value,
            height: 'auto',
            minHeight: minHeight,
            language: editorLanguage(),
            usageStatistics: false,
            toolbarItems: [
                ['heading', 'bold', 'italic'],
                ['ul', 'ol', 'quote'],
                ['link']
            ]
        });

        editor.on('change', function () {
            area.value = cleanMarkdown(editor.getMarkdown());
        });

        var form = area.closest('form');
        if (form) {
            form.addEventListener('submit', function () {
                area.value = cleanMarkdown(editor.getMarkdown());
            });
        }
    });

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
/* Единая инициализация TinyMCE (GPL) для форм админки */
(function () {
    "use strict";

    var areas = document.querySelectorAll("textarea[data-rich-editor]");
    if (!areas.length || typeof window.tinymce === "undefined") {
        return;
    }

    var docLang = (document.documentElement.lang || "ru").toLowerCase();
    var useRu = !docLang.startsWith("en");

    areas.forEach(function (textarea, index) {
        if (!textarea.id) {
            textarea.id = "rich-editor-" + index;
        }

        var height = parseInt(textarea.dataset.richEditor, 10) || 340;

        var config = {
            target: textarea,
            license_key: "gpl",
            height: height,
            min_height: 180,
            menubar: false,
            branding: false,
            promotion: false,
            resize: true,
            plugins: "lists link table code fullscreen",
            toolbar: "undo redo | blocks | bold italic underline strikethrough | bullist numlist blockquote | link table | removeformat code fullscreen",
            block_formats: "Абзац=p; Заголовок 2=h2; Заголовок 3=h3; Заголовок 4=h4",
            link_default_target: "_blank",
            link_assume_external_targets: "https",
            content_style: "body { font-family: Manrope, system-ui, -apple-system, sans-serif; font-size: 15px; line-height: 1.65; color: #111827; padding: 8px 12px; } p { margin: 0 0 0.75em; } h2, h3, h4 { margin: 1em 0 0.5em; }",
            setup: function (editor) {
                editor.on("init", function () {
                    editor.save();
                    var form = textarea.closest("form");
                    if (form) {
                        form.dispatchEvent(new CustomEvent("be:editor-ready"));
                    }
                });

                editor.on("input change undo redo", function () {
                    editor.save();
                    textarea.dispatchEvent(new Event("input", { bubbles: true }));
                });
            }
        };

        if (useRu) {
            config.language = "ru";
            config.language_url = "https://cdn.jsdelivr.net/npm/tinymce-i18n@26.11.2/langs7/ru.min.js";
        }

        window.tinymce.init(config);
    });
})();
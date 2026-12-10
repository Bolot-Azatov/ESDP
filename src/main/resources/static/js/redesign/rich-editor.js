/* Единая инициализация TinyMCE (GPL) для форм админки */
(function () {
    "use strict";

    var areas = document.querySelectorAll("textarea[data-rich-editor]");
    if (!areas.length || typeof window.tinymce === "undefined") {
        return;
    }

    var docLang = (document.documentElement.lang || "ru").toLowerCase();
    var useRu = !docLang.startsWith("en");

    function uploadImage(blobInfo) {
        var tokenMeta = document.querySelector('meta[name="_csrf"]');
        var headerMeta = document.querySelector('meta[name="_csrf_header"]');
        var headers = {};
        if (tokenMeta && headerMeta) {
            headers[headerMeta.content] = tokenMeta.content;
        }
        var data = new FormData();
        data.append("file", blobInfo.blob(), blobInfo.filename());
        return fetch("/admin/content-images", {
            method: "POST",
            headers: headers,
            body: data,
            credentials: "same-origin"
        }).then(function (response) {
            return response.json().catch(function () {
                return {};
            }).then(function (json) {
                if (!response.ok || !json.location) {
                    throw new Error(json.error || ("HTTP " + response.status));
                }
                return json.location;
            });
        });
    }

    areas.forEach(function (textarea, index) {
        if (!textarea.id) {
            textarea.id = "rich-editor-" + index;
        }

        var height = parseInt(textarea.dataset.richEditor, 10) || 340;

        var config = {
            target: textarea,
            // Все плагины, тема, иконки и стили загружаются с нашего сайта.
            base_url: "/js/vendor/tinymce",
            suffix: ".min",
            license_key: "gpl",
            height: height,
            min_height: 180,
            menubar: false,
            branding: false,
            promotion: false,
            resize: true,
            plugins: "lists link image table code fullscreen",
            toolbar: "undo redo | blocks | bold italic underline strikethrough | bullist numlist blockquote | link image table | removeformat code fullscreen",
            image_uploadtab: true,
            image_dimensions: false,
            automatic_uploads: true,
            paste_data_images: false,
            images_file_types: "jpg,jpeg,png,webp",
            images_upload_url: "/admin/content-images",
            images_upload_handler: uploadImage,
            relative_urls: false,
            remove_script_host: true,
            block_formats: docLang.startsWith("en")
                ? "Paragraph=p; Heading 2=h2; Heading 3=h3; Heading 4=h4"
                : (docLang.startsWith("ky")
                    ? "Абзац=p; Аталыш 2=h2; Аталыш 3=h3; Аталыш 4=h4"
                    : "Абзац=p; Заголовок 2=h2; Заголовок 3=h3; Заголовок 4=h4"),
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
            config.language_url = "/js/vendor/tinymce/langs/ru.js";
        }

        window.tinymce.init(config);
    });
})();
// 128.4: клик по строке раскрывает рецензию под ней, без перехода на другую страницу.
// 128.5: при первом открытии новой рецензии уменьшаем бейдж в меню.
document.querySelectorAll(".pr-row").forEach(function (row) {
    row.addEventListener("click", function (event) {
        if (event.target.closest("a")) {
            return;
        }

        var detailRow = row.nextElementSibling;
        if (!detailRow.hidden) {
            detailRow.hidden = true;
            return;
        }

        var cell = detailRow.querySelector("td");
        if (cell.dataset.loaded) {
            detailRow.hidden = false;
            return;
        }

        fetch(row.dataset.detailUrl, {credentials: "same-origin"})
            .then(function (response) {
                if (!response.ok) {
                    throw new Error(response.status);
                }
                return response.text();
            })
            .then(function (html) {
                cell.innerHTML = html;
                cell.dataset.loaded = "true";
                detailRow.hidden = false;

                var mark = row.querySelector(".pr-new");
                if (mark) {
                    mark.remove();
                    var badge = document.querySelector("[data-feedback-badge]");
                    if (badge) {
                        var count = parseInt(badge.textContent, 10) - 1;
                        if (count > 0) {
                            badge.textContent = count;
                        } else {
                            badge.remove();
                        }
                    }
                }
            });
    });
});

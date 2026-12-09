document.querySelectorAll(".pr-row").forEach(function (row) {
    row.addEventListener("click", function (event) {
        if (event.target.closest("a")) {
            return;
        }

        toggleDetails();
    });

    var toggle = row.querySelector(".pr-toggle");
    var detailRow = row.nextElementSibling;
    var cell = detailRow.querySelector("td");
    var loading = false;

    function setExpanded(expanded) {
        detailRow.hidden = !expanded;
        row.classList.toggle("is-open", expanded);
        if (toggle) {
            toggle.setAttribute("aria-expanded", String(expanded));
        }
    }

    function toggleDetails() {
        if (loading) {
            return;
        }
        if (!detailRow.hidden) {
            setExpanded(false);
            return;
        }
        if (cell.dataset.loaded) {
            setExpanded(true);
            return;
        }

        loading = true;
        if (toggle) {
            toggle.setAttribute("aria-busy", "true");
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
                setExpanded(true);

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
            })
            .catch(function () {
                // Permit retry; do not mark an unsuccessful response as loaded.
                cell.dataset.loaded = "";
            })
            .finally(function () {
                loading = false;
                if (toggle) {
                    toggle.removeAttribute("aria-busy");
                }
            });
    }
});
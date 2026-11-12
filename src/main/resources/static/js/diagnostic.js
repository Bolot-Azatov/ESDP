document.querySelectorAll(".diagnostic__question, .quiz__question").forEach(function (question) {
    const radios = question.querySelectorAll("input[type=radio]");

    radios.forEach(function (radio) {
        radio.addEventListener("invalid", function () {
            question.classList.add("is-missing");
            radios[0].setCustomValidity(question.dataset.message);
        });

        radio.addEventListener("change", function () {
            question.classList.remove("is-missing");
            radios[0].setCustomValidity("");
        });
    });
});

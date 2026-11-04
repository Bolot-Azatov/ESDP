(function () {

    var forms = Array.prototype.slice.call(document.querySelectorAll('form[method=post]'));
    var submitting = false;

    function snapshot(form) {
        var parts = [];
        new FormData(form).forEach(function (value, name) {
            parts.push(name + '=' + (typeof value === 'string' ? value : value.name));
        });
        return parts.join('&');
    }

    var initial = forms.map(snapshot);

    forms.forEach(function (form) {
        form.addEventListener('submit', function () {
            submitting = true;
        });
    });

    window.addEventListener('beforeunload', function (event) {
        if (submitting) {
            return;
        }
        var changed = forms.some(function (form, index) {
            return snapshot(form) !== initial[index];
        });
        if (changed) {
            event.preventDefault();
            event.returnValue = '';
        }
    });
})();

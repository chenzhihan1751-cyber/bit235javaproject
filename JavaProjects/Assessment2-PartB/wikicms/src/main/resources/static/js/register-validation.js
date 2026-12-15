/*
 * Client-side checks for the register page.
 * Only the two passwords matching is checked here; the server repeats every
 * rule on its own.
 */
(function () {
    'use strict';

    var form = document.getElementById('register-form');
    if (form) {
        var password = document.getElementById('password');
        var confirm = document.getElementById('confirmPassword');
        var errorBox = document.getElementById('register-error');

        form.addEventListener('submit', function (event) {
            if (password.value !== confirm.value) {
                event.preventDefault();
                errorBox.hidden = false;
                errorBox.textContent = 'The two passwords do not match.';
                confirm.focus();
                return;
            }
            errorBox.hidden = true;
        });
    }
})();
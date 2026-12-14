/*
 * Client-side validation for the admin forms.
 * BIT235 Assessment 2 Part B - Chen Zhihan (S1580887)
 *
 * The browser validates first so an obvious mistake is caught before a request
 * is sent, which is the "minimise server calls" requirement. The server repeats
 * every check, because JavaScript can be turned off and a request can be sent
 * without a browser at all.
 */
(function () {
    'use strict';

    var MIN_TITLE = 5;
    var MIN_BODY = 20;

    /* Show a message above the form and focus the first field at fault. */
    function showProblems(box, problems, field) {
        box.hidden = false;
        box.textContent = problems.join(' ');
        if (field) {
            field.focus();
        }
    }

    /* ---- Create / edit article ---------------------------------------- */
    var articleForm = document.getElementById('article-form');
    if (articleForm) {
        var titleField = document.getElementById('title');
        var bodyField = document.getElementById('content');
        var categoryField = document.getElementById('categoryId');
        var errorBox = document.getElementById('form-error');
        var counter = document.getElementById('content-count');

        /* Live character count, so the limit is visible while typing. */
        function updateCount() {
            if (counter && bodyField) {
                counter.textContent = bodyField.value.length;
            }
        }
        if (bodyField) {
            bodyField.addEventListener('input', updateCount);
            updateCount();
        }

        articleForm.addEventListener('submit', function (event) {
            var problems = [];
            var firstBad = null;

            var title = (titleField.value || '').trim();
            if (title.length === 0) {
                problems.push('A title is required.');
                firstBad = firstBad || titleField;
            } else if (title.length < MIN_TITLE) {
                problems.push('The title needs at least ' + MIN_TITLE + ' characters.');
                firstBad = firstBad || titleField;
            } else if (title.indexOf('<') !== -1 || title.indexOf('>') !== -1) {
                problems.push('The title cannot contain angle brackets.');
                firstBad = firstBad || titleField;
            }

            var body = (bodyField.value || '').trim();
            if (body.length === 0) {
                problems.push('The article body is required.');
                firstBad = firstBad || bodyField;
            } else if (body.length < MIN_BODY) {
                problems.push('The article body needs at least ' + MIN_BODY + ' characters.');
                firstBad = firstBad || bodyField;
            }

            if (!categoryField.value) {
                problems.push('Choose a category.');
                firstBad = firstBad || categoryField;
            }

            if (problems.length > 0) {
                event.preventDefault();
                showProblems(errorBox, problems, firstBad);
                return;
            }

            errorBox.hidden = true;
            /* Confirmation before saving, as asked for in the brief. */
            if (!window.confirm('Save this article?')) {
                event.preventDefault();
            }
        });
    }

    /* ---- Delete an article -------------------------------------------- */
    var deleteForm = document.getElementById('delete-form');
    if (deleteForm) {
        deleteForm.addEventListener('submit', function (event) {
            if (!window.confirm('Delete this article permanently? This cannot be undone.')) {
                event.preventDefault();
            }
        });
    }

    /* ---- Create a category -------------------------------------------- */
    var categoryForm = document.getElementById('category-form');
    if (categoryForm) {
        var nameField = document.getElementById('name');
        categoryForm.addEventListener('submit', function (event) {
            var name = (nameField.value || '').trim();
            if (name.length < 3) {
                event.preventDefault();
                window.alert('The category name needs at least 3 characters.');
                nameField.focus();
                return;
            }
            if (!window.confirm('Create this category?')) {
                event.preventDefault();
            }
        });
    }
})();
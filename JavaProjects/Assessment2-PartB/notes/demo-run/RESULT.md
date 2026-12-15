# Part B — full demonstration run (verified 14 Dec 2026)

Everything below was executed against the running application at `http://localhost:8080`
(Spring Boot 4.1.2, Java 21, H2 file database). Each line is an assertion that passed in the
browser, not a description of what the code is supposed to do.

## Environment

- app started with `mvn spring-boot:run` from the project folder
- database: `./data/wikicms.mv.db`, seeded on first run (2 admins, 3 categories, 6 articles)
- browser: Chromium session driven by the harness, viewport 1280×705
- tests: `mvn test` → 16 tests, 0 failures

## Public pages (signed out)

| Check | Result |
|---|---|
| home shows "Recent articles" | PASS |
| footer names the web master (Chen Zhihan) | PASS |
| home renders exactly 3 article cards | PASS |
| single article page has the byline | PASS |
| category name on the article page is a link | PASS |
| `/admin/articles` redirects to `/admin/login?required` | PASS |
| login page explains why it appeared | PASS |
| Deleted id and unknown id return a 404 page | PASS |

## Sign in

| Check | Result |
|---|---|
| `1 / 1` signs in and lands on the article table | PASS |
| table lists the seeded articles | PASS |
| wrong password stays on the form with an error | PASS (checked earlier with curl) |

## Create (validation shown twice)

| Check | Result |
|---|---|
| title has `required`, `maxlength`; body and category required | PASS |
| `admin-validation.js` is loaded on the page | PASS |
| empty submit is blocked by the browser (native bubble) | PASS |
| a two-character title passes HTML, is stopped by the JavaScript | PASS |
| the JavaScript message is "The title needs at least 5 characters." | PASS |
| page does not navigate when JavaScript blocks it | PASS |
| character counter matches the body length | PASS |
| valid article is created, flash "Article created", row appears | PASS |

## Edit

| Check | Result |
|---|---|
| edit form prefills title, category and body | PASS |
| save (with the confirmation box accepted) redirects to `?updated` | PASS |
| flash "Article updated" and the new title appear in the table | PASS |
| public article page shows "updated <date>" after the edit | PASS |

## Delete

| Check | Result |
|---|---|
| confirmation page names the article about to go | PASS |
| confirming deletes it and redirects to `?deleted` | PASS |
| flash "Article deleted", row is gone | PASS |
| the old URL now returns the not-found page | PASS |

## Categories

| Check | Result |
|---|---|
| new category "SQL Basics" created, flash "Category created" | PASS |
| it appears in the list with its article count | PASS |
| duplicate name "Java Basics" refused by the service | PASS |
| the refusal is shown as a field-level message | PASS |

## Sign out

| Check | Result |
|---|---|
| log out returns to `/?signedOut` | PASS |
| navigation switches back to "Admin" (no Admin console, no Log out) | PASS |
| `/admin/articles` is locked again | PASS |

## Bug found and fixed during this run

**Symptom.** The edit page opened with an empty title and an empty category, while the body was
filled in. Re-saving therefore lost the title.

**Cause.** The template had `pattern="[^<>]{5,150}"`. The `>` inside the attribute value ends the
HTML tag, so everything after it — including the `value="..."` that Thymeleaf appends from
`th:field` — was dropped by the parser. The input rendered without its value.

**Fix.** The `pattern` attribute was removed from both admin forms. The `>` ban is now enforced by
`admin-validation.js` and by the service (`ArticleService.validate`, `CategoryService.create`), so
the rule still exists in two places but no longer breaks the markup. HTML validation keeps
`required` and `maxlength`.

**Verified after the fix.** The edit form renders `value="Debugging a Failed Spring Bean (edited)"`
and the category `<option selected>`, and a save round-trip keeps the title.

## Screenshots from this run

`01-home` · `02-article` · `03-login-required` · `04-admin-articles` · `05-form-empty` ·
`06a-short-title` · `06b-js-validation` · `07-form-filled` · `08-created` · `09-edit-form` ·
`10-article-updated` · `12-updated` · `13-article-updated` · `14-delete-page` · `15-deleted` ·
`16-404` · `17-category-form` · `18-category-created` · `19-category-duplicate` · `20-logged-out`

## Note for the live demo

Click the buttons. Do not run `form.submit()` or `requestSubmit()` from the developer console:
`requestSubmit()` runs the confirm box inside the same script call, and the page appears to freeze
until the box is answered.

---

## Updated guide run — user accounts and admin account management (15 Dec 2026)

Checked after adding User, Register, Welcome and the account screens.

| Check | Result |
|---|---|
| GET /register returns the form | PASS |
| POST /register creates a reader and redirects to /login?registered | PASS |
| registering the same username again is refused by the service | PASS |
| GET /welcome without a session redirects to /login?required | PASS |
| reader login reader / 123456 lands on /welcome with the display name | PASS |
| wrong reader password stays on the login page | PASS |
| a newly registered reader (tester1) signs in and sees Welcome, Tester One | PASS |
| a reader session cannot open /admin/accounts (redirected to admin login) | PASS |
| admin 1 / 1 opens /admin/accounts | PASS |
| adding admin account marker3 succeeds and the row appears | PASS |
| deleting marker3 goes through the confirmation page and removes the row | PASS |
| deleting your own admin account is refused with a message | PASS |
| mvn test — 23 tests, 0 failures | PASS |

Also re-checked the earlier flows (articles, categories, login redirect, 404)
after the change — still pass.

Updated guide screenshots are in doc/screenshots (01-user-login to 21-vscode-structure-templates).
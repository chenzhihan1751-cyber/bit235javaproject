# BIT235 Assessment 2 Part B — Demonstration Preparation

Chen Zhihan / S1580887. This sheet is for the in-class demo. Read sections 1–4 until
you can say them without looking; the rest is backup.

---

## 0. Five minutes before class

1. `cd` into `wikicms` and run `mvn spring-boot:run` (or `java -jar target/wikicms-0.0.1-SNAPSHOT.jar`).
2. Open `http://localhost:8080` in one tab. Open `/admin/login` in a second tab.
3. Sign in once as `zhihan / 123`, click around, then **log out** so the demo starts logged out.
4. In VS Code have these four files open in tabs:
   `ArticleController.java`, `ArticleService.java`, `ArticleRepository.java`, `article-form.html`.
5. Have the console visible (the Hibernate SQL lines are good evidence later).

If 8080 is busy: `netstat -ano | findstr :8080` then stop that PID.
If the app will not start after a crash: close it, delete the `data` folder, start again
(the seeder rebuilds the two admins, three categories and six articles).

---

## 1. The 30-second version (say this first)

> This is a Spring Boot MVC wiki. There are two kinds of page. Public pages let anyone
> read articles and categories. The admin area is behind a session check. Every write goes
> through the same path: the controller takes the request, the service checks the rules,
> the repository talks to the H2 database, and a Thymeleaf template renders the result.
> The workflow I implemented in full is article CRUD.

---

## 2. The request journey — the question they always ask

They will say: *"Explain how a request moves from the browser to your controller."*
Answer with this exact chain for `/articles/3`:

1. The browser sends `GET /articles/3`.
2. Tomcat receives it and passes it to Spring's `DispatcherServlet`.
3. The handler mapping looks for a method mapped to that path and finds
   `ArticleController.detail(Long id)`.
4. Spring binds the `3` out of the URL into `id` (`@PathVariable`).
5. The controller calls `articleService.getById(3L)`.
6. The service calls `articleRepository.findById(3L)`. That interface is a
   `JpaRepository`, so Spring Data writes the query for me; Hibernate turns it into
   `select ... from articles where id=?`.
7. The row comes back as an `Article` object, with its `Category` attached through the
   `category_id` foreign key.
8. The controller puts it in the model: `model.addAttribute("article", article)` and
   returns the string `"article"`.
9. The view resolver turns that into `templates/article.html`; Thymeleaf fills in
   `th:text`, `th:href` and the fragments, and writes HTML.
10. The browser renders it, and pulls `wiki.css`, the logo SVG and any JS from
    `/static`.

Then add one sentence: *"So it is one call down the layers and one string back, and the
template is the only place that knows about HTML."*

---

## 3. Layer by layer — one line each

| Layer | Package | What it does | Say this |
|---|---|---|---|
| Model | `model` | `Admin`, `Category`, `Article` + `ArticleForm`, `CategoryForm`, `CategoryCard` | "These are the things the app is about. The JPA annotations say which table and which column, and `@ManyToOne` says many articles belong to one category." |
| Repository | `repository` | three interfaces extending `JpaRepository` | "No implementation. The method name `findByCategoryIdOrderByCreatedAtDesc` is the query." |
| Service | `service` | `AdminService`, `ArticleService`, `CategoryService` | "The rules live here: a title needs five characters, a category name cannot repeat, and the password is hashed here." |
| Controller | `controller` | public pages, login, admin CRUD | "The controller stays thin: read the request, call the service, choose the view." |
| Templates | `templates` | pages + `fragments/layout.html` | "Head, navigation and footer are fragments, so the menu is written once." |
| Config | `config` | password encoder, interceptor, MVC registration, seeder | "This is the wiring: the BCrypt bean, the login check, and the sample data." |

---

## 4. Live demo script — about four minutes

**a) Home (public).**
Point at the cards: *"Each card is the newest articles, cut to 140 characters by
`TextUtils.summarise`, with a Read more link. The body is not loaded onto this page — only
the summary is calculated from it."*

**b) One article.**
Click a card. *"The category name at the top is a link; it goes to every article in that
category."* Click it, then go back.

**c) The protected area.**
Open `/admin/articles` in the logged-out tab. You land on the login page with
"Please sign in before opening the admin console."
Say: *"That redirect did not come from the controller. `AdminAuthInterceptor` runs before
the controller and returns false after sending the redirect, so the controller method
never executes. `WebConfig` registers it for `/admin/**` and excludes `/admin/login`, or
the login page itself would be locked."*

**d) Login.**
`1 / 1`. *"The password is compared as a BCrypt hash; `AdminService.authenticate` asks the
encoder to match, and nothing plain text is ever stored. This account exists only because
the brief asks for a 1/1 test record."*

**e) Dashboard.**
*"Two counts and the five most recent articles. The counts come from the services, not
from the template."*

**f) Manage articles.**
*"One table: title, category, author, created date, and Edit / Delete on each row."*

**g) Create — show validation twice.**
Click New article, then click **Create article** with everything empty. The browser refuses
and puts the bubble on the first field: *"that is HTML validation — `required` and the
`maxlength` ceiling."*
Then type a two-letter title with a long enough body and submit: *"HTML is happy, because
`required` and the ceiling are all it checks. This is where my JavaScript in
`admin-validation.js` takes over — it enforces the five character minimum, refuses angle
brackets, and puts the message above the form."* The field keeps the text and gets the focus.
Then fill it properly, submit, and the confirm box appears: *"the brief asks for a
confirmation before saving."* Confirm → back on the table with "Article created."

**h) Edit.**
Click Edit, change the title, Save changes, confirm. *"After the POST the controller
returns a redirect, not a page — Post/Redirect/Get — so pressing F5 does not insert the
article again."*

**i) Delete.**
Click Delete. *"This is a confirmation page, not a delete. It shows exactly what will go."*
Click **Delete this article**, the second confirm box appears, confirm.
*"Deleting is a POST to `/admin/articles/{id}/delete`. A link would let a prefetch or a
stray click destroy data."*
Then open the old URL: the 404 page. *"`NotFoundException` from the service, caught by
`GlobalExceptionHandler`, which also sets the 404 status."*

**j) Category.**
Manage categories → type "Databases" → Create → confirm → it appears in the list with its
article count.

**k) Log out.**
Log out returns to the home page and the nav changes back to "Admin".

---

## 5. Small changes you may be asked to make on the spot

Pick one, say the file name out loud, make the edit, refresh, done.

1. **Preview length** — `model/Article.java`, `getSummary()`: change `140` to `80`. Refresh home.
2. **How many articles on the home page** — `controller/HomeController.java`,
   `RECENT_ARTICLE_LIMIT = 3` → `5`.
3. **Minimum title length** — `service/ArticleService.java`, `MIN_TITLE_LENGTH = 5` → `10`,
   and the same number in `static/js/admin-validation.js` (`MIN_TITLE`). Explain that the rule
   lives in two places on purpose: the browser gives the fast message, the server is the one that
   cannot be bypassed.
4. **BCrypt cost** — `config/PasswordConfig.java`, `new BCryptPasswordEncoder()` →
   `new BCryptPasswordEncoder(12)`. *"Higher cost, slower hash, harder to brute force."*
   Existing hashes still verify because the cost is stored inside the hash.
5. **New line on the article page** — `templates/article.html`, add
   `<p th:text="'Words: ' + ${article.content.length()}"></p>`.
6. **Different order on the articles page** — `repository/ArticleRepository.java`,
   change `findAllByOrderByCreatedAtDesc` to `findAllByOrderByTitleAsc` and update the two callers.

---

## 6. Likely questions, short answers

**Why BCrypt and not MD5 or SHA-256?**
They are fast, which is exactly wrong for passwords: a stolen table can be tested billions of
times a second. BCrypt is deliberately slow and the cost factor can be raised.

**Where is the salt?**
Inside the stored hash. The first part of the string is the algorithm and cost, then 22
characters of salt, then the hash. That is why the same password hashed twice gives two
different strings and both still match.

**Could you store plain text and compare?**
It works, and it is wrong: one leaked table gives away every password, and people reuse
passwords. Hashing makes the stored value useless on its own.

**What happens if I open /admin/articles without logging in?**
`AdminAuthInterceptor.preHandle` finds no `signedInAdmin` in the session, sends a redirect
to `/admin/login?required` and returns `false`, so the request stops there.

**Session or cookie?**
The session lives on the server. The browser only holds `JSESSIONID`, and it sends it on
every request. That cookie is how the server knows it is the same admin on the next page.

**Why an interceptor and not a filter?**
A filter sits in front of Spring MVC and does not know which controller will run. An
interceptor runs after the handler is chosen, so I can match on `/admin/**` and skip
`/admin/login` cleanly.

**Explain the relationship.**
One `Category` has many `Article`s; each `Article` has exactly one `Category`. On the
`Article` side `@ManyToOne` + `@JoinColumn(name = "category_id")` owns the foreign key. On
the `Category` side `@OneToMany(mappedBy = "category")` says "the other side owns this".

**What does `ddl-auto=update` do?**
Hibernate compares the entity classes with the tables and adds what is missing at start-up.
It is convenient for coursework; a production system would use a migration tool.

**Why is `getSummary()` annotated `@Transient`?**
It is calculated from the body, not a column. `@Transient` tells JPA not to map it.

**Why does the service throw an exception instead of returning null?**
A null would be ignored by the controller and turn into a confusing 500 later. A
`FormValidationException` carries the field messages, so the form goes back with the error
next to the right input, and `NotFoundException` becomes the 404 page.

**What is Post/Redirect/Get?**
The POST does the work and answers with a redirect. The browser then does a GET, so
refreshing repeats the harmless GET instead of the insert.

**How do you stop XSS?**
Every value is written with `th:text`, which escapes `<`, `>`, `&`. If I put
`<script>alert(1)</script>` in an article body it appears as text. I never use `th:utext` or
build HTML by joining strings.

**How do you stop SQL injection?**
I never build SQL. The repository methods are derived queries, and Hibernate sends the
value as a bind parameter, so a quote in the input stays data.

**Why is delete a POST?**
A GET can be triggered by an image tag, a prefetch or a link scanner. Delete only happens
after the confirmation page and the confirm box.

**What if two admins delete the same article at once?**
The second one gets the not-found page. I did not add optimistic locking (`@Version`);
with more time that is the fix.

**How would you add a second admin?**
`AdminService.createAdmin(username, rawPassword, displayName)` already hashes and saves;
it needs a form and a route. I kept the UI to what the brief asked for.

**Why is there no Spring Security login page?**
I only pulled in `spring-security-crypto` for BCrypt. The login check is my own service and
interceptor, which the brief allows, and it means I can explain every step. Full Spring
Security would also bring CSRF protection and a filter chain — the trade-off is less of the
flow is mine.

**Where does the data come from on a fresh run?**
`DataSeeder` implements `CommandLineRunner`: if the `admins` table is empty it creates
`zhihan/123` and `1/1` with hashed passwords, and if `categories` is empty it adds three
categories and six articles. It only runs on an empty database, so your demo data survives a
restart.

**What is the 1/1 account for?**
The brief requires a test record so marking is quick. It would be deleted before a real
deployment.

---

## 7. Weak points — say them before they find them

- No pagination: fine for six articles, wrong for six hundred.
- Category has create and list only. The brief allows CRUD on either Articles or
  Categories; I chose Articles and implemented it completely.
- No `@Version` on the entities, so the last write wins.
- No CSRF token, because there is no Spring Security filter chain.
- Passwords have no strength rule beyond "not empty".
- The H2 console is off; the data is inspected by querying the repository in a test.

Saying one of these first makes the rest of the answers more believable.

---

## 8. Vocabulary to have ready

MVC · DispatcherServlet · handler mapping · view resolver · model attribute · entity ·
persistence context · transaction · lazy vs eager loading · derived query · interceptor ·
session · JSESSIONID · hash and salt · Post/Redirect/Get · XSS · SQL injection ·
dependency injection · bean · starter · auto-configuration · foreign key.

---

## 9. Self-test — say these out loud, no notes

1. "A request for /articles/3 hits the DispatcherServlet, the handler mapping finds
   `ArticleController.detail`, Spring binds the 3, the controller calls the service, the
   service calls the repository, the row comes back as an Article, it goes into the model,
   and Thymeleaf renders article.html."
2. "The interceptor blocks /admin/** before the controller runs, except the login page."
3. "The service holds the rules; the controller only moves data and chooses a view."
4. "The password is a BCrypt hash; the salt is inside the hash; nothing plain text is stored."
5. "Create and update end with a redirect so a refresh cannot repeat the write."

---

## 10. 中文备忘（自己看）

- 老师最常问的一条是「一次请求怎么走」，第 2 节那十步背下来就能过。
- 演示顺序：先看公开页 → 未登录点 Admin 被拦 → 登录 → 增 → 改（有确认）→ 删（两处确认）→ 建分类 → 退出。
- 被要求现场改代码时，选第 5 节第 1 或第 2 条，改完刷新页面，改动立刻可见，最稳。
- 万一跑不起来：关掉程序 → 删 `data` 文件夹 → 重开，数据会自动重建（两个账号、三个分类、六篇文章）。
- 说不到的地方不要编。直接说"这部分我没做，如果做我会……"，比瞎讲得分高。

---

## 11. Updated guide — extra pages (user login, register, admin accounts)

The updated guide adds these screens: User Login, User Welcome Page, Admin
Login, Admin Welcome Page, Register, Managing Accounts, Admin Account
Addition, Admin Account Deletion.

**What was added**

| Page | Route | Who | What it does |
|---|---|---|---|
| Register | `GET/POST /register` | anyone | `UserController.register` → `UserService.register` checks the fields, hashes the password with the same BCrypt bean, saves a `User` row in `users`. |
| User Login | `GET/POST /login` | anyone | `UserService.authenticate` compares the password with the stored hash; on success writes `signedInUser` / `signedInUserName` into the session and redirects to `/welcome`. |
| User Welcome | `GET /welcome` | signed-in reader | reads the session; without it redirects to `/login?required`. Shows the reader's display name. |
| Admin Login | `GET/POST /admin/login` | admin | unchanged, still `AdminService.authenticate`. |
| Admin Welcome | `GET /admin` | admin | the dashboard, now greets the signed-in admin. |
| Managing Accounts | `GET /admin/accounts` | admin | `AdminService.listAll()` table of administrators. `(you)` marks the signed-in one. |
| Account Addition | `GET/POST /admin/accounts/new` | admin | `AdminService.createAdmin` (same hashing as before) creates a new admin. |
| Account Deletion | `GET/POST /admin/accounts/{id}/delete` | admin | confirmation page, then `AdminService.deleteAccount` deletes. |

**Two session attributes, two roles.** `AdminAuthInterceptor` checks
`signedInAdmin`; the reader pages check `signedInUser`. They live in the same
`HttpSession` but are different keys, so being signed in as a reader does not
open `/admin/**`. That is the line to say if asked "how do you stop a reader
editing articles".

**Why a separate `User` entity instead of reusing `Admin`?** A reader has no
relationship to articles or categories; admins do not belong in a reader list on
the welcome page. Two tables keeps the two roles apart in the data model too.

**Guards on account deletion.** You cannot delete the account you are signed in
with, and the last remaining admin cannot be removed. Both are checked in
`AdminService.deleteAccount`, so a hand-made request is refused as well.

**Live demo (about 90 seconds)**

1. `/register` → fill the form → Register → lands on `/login` with "Account
   created. Please sign in." Use a new username each time, e.g. `tester1`.
2. Login as the new reader → `/welcome` greets by display name. Point at the
   nav: "Welcome, Tester One". 
3. Sign out. Open `/admin/login` in another tab and say why there are two login
   pages: "admin accounts and reader accounts are separate; only the admin
   session opens `/admin`."
4. Admin `1 / 1` → Admin console → Manage accounts.
5. Add admin account → `marker3` / a six-character password → confirm → back on
   the list with "Admin account created."
6. Click Delete on `marker3` → confirmation page → Delete account → confirm
   dialog → "Admin account deleted."
7. Point at the `(you)` row: "My own row has no Delete link; the service also
   refuses it, so I cannot lock myself out."

**Possible questions about the new pages**

*Why does registering not sign the user in automatically?* It could; I chose
register → redirect to login so the user types the password once more and sees
the login page. That also makes the demo two clear steps.

*Why are User and Admin passwords hashed with the same encoder?* `PasswordConfig`
provides one `PasswordEncoder` bean, injected into both `AdminService` and
`UserService`. BCrypt encodes the salt together with the hash.

*How does `/welcome` know who is signed in?* The session attribute
`signedInUser`; the browser only carries the `JSESSIONID` cookie.

*What stops a reader from deleting an admin?* `/admin/**` goes through
`AdminAuthInterceptor`, which looks for the admin session attribute. The reader
session has a different attribute name.

---

## 12. Demo checklist for the updated screens

- [ ] `/register` with a fresh username → "Account created. Please sign in."
- [ ] `/login` as that user → `/welcome` says "Welcome, <display name>"
- [ ] `/login` wrong password → stays on the page with "Invalid username or password."
- [ ] `/welcome` while signed out → redirected to `/login?required`
- [ ] `/admin/login` as `1 / 1` → dashboard greets "Welcome, Test Admin."
- [ ] `/admin/accounts` shows admin accounts with `(you)` on your own row
- [ ] add admin account `marker3` → "Admin account created." → row appears
- [ ] delete `marker3` → confirmation page → confirm → "Admin account deleted."
- [ ] own row has no Delete link; self-delete is refused


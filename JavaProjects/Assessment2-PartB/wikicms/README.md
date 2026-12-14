# Campus Wiki - BIT235 Assessment 2 Part B

Wiki content management and admin console built with Spring Boot, Thymeleaf and H2.
Student: Chen Zhihan (S1580887)

## Running the project

The project needs JDK 21 and Maven. From this folder:

    mvn spring-boot:run

Then open http://localhost:8080.

The H2 database file is created automatically in `./data` on the first run, so
nothing has to be installed or configured before the project starts.

## Signing in

| Username | Password | Note |
|----------|----------|------|
| zhihan   | 123      | the student account |
| 1        | 1        | the test account required by the brief |

Both passwords are stored as BCrypt hashes in the `admins` table. The plain text
is never written to the database.

## Pages

- `/` home page, preview of the three most recent articles
- `/articles` every article, newest first
- `/articles/{id}` one article, with its category as a link
- `/categories` all categories with the number of articles in each
- `/categories/{id}` one category and its articles
- `/admin/login` sign in
- `/admin` admin dashboard
- `/admin/articles` create, edit and delete articles
- `/admin/categories` create a category

Everything under `/admin` except the login page is protected by
`AdminAuthInterceptor`, which redirects a visitor without a session back to the
login page.

## Project layout

    src/main/java/au/edu/mp/wikicms
      config      password encoder, login interceptor, MVC registration, data seeder
      controller  public pages, login, admin article CRUD, admin categories
      model       Admin, Category, Article entities and the form objects
      repository  Spring Data JPA interfaces
      service     business rules and validation
      util        small text helper
    src/main/resources
      templates   Thymeleaf pages, fragments/layout.html holds head, nav and footer
      static      css/wiki.css, js/admin-validation.js, images/wiki-logo.svg

## Tests

    mvn test

Sixteen JUnit tests cover the login check (correct password, wrong password,
unknown user, blank input, hash not plain text), the article rules (validation,
create, update, delete, missing record) and the preview helper.

## Data model

One Category has many Articles; each Article belongs to exactly one Category.
The `articles` table holds a `category_id` foreign key. Entities are mapped with
JPA annotations and the tables are created by Hibernate on start-up
(`spring.jpa.hibernate.ddl-auto=update`).
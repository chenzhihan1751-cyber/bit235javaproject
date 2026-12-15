# Campus Wiki - BIT235 Assessment 2 Part B

Wiki content management and admin console built with Spring Boot, Thymeleaf and H2.
Student: Chen Zhihan (S1580887)

## Running the project

The project needs JDK 21 and Maven. From this folder:

    mvn spring-boot:run

Then open http://localhost:8080.

The H2 database file is created automatically in `./data` on the first run, so
nothing has to be installed or configured before the project starts.

## Accounts

| Role  | Username | Password |
|-------|----------|----------|
| Admin | zhihan   | 123      |
| Admin | 1        | 1        |
| User  | reader   | 123456   |

The `1 / 1` admin is the test account required by the brief. All passwords are
stored as BCrypt hashes in the database, never as plain text. New readers can
register at `/register`.

## Pages

Public pages (anyone):

- `/` home page, preview of the three most recent articles
- `/articles` every article, newest first
- `/articles/{id}` one article, with its category as a link
- `/categories` all categories with the number of articles in each
- `/categories/{id}` one category and its articles

Reader pages:

- `/register` create a reader account
- `/login` reader sign in
- `/welcome` welcome page shown after signing in as a reader
- `POST /logout` sign out

Admin pages (session protected, everything under `/admin` except the login page):

- `/admin/login` admin sign in
- `/admin` admin welcome page / dashboard
- `/admin/articles` create, edit and delete articles
- `/admin/categories` create a category
- `/admin/accounts` list admin accounts, add a new one, delete one

`AdminAuthInterceptor` protects `/admin/**`, `UserController` checks the user
session on `/welcome`.

## Project layout

    src/main/java/au/edu/mp/wikicms
      config      password encoder, login interceptor, MVC registration, data seeder
      controller  public pages, login/register/welcome, admin article CRUD,
                  admin categories, admin accounts
      model       Admin, Category, Article, User entities and the form objects
      repository  Spring Data JPA interfaces
      service     business rules and validation
      util        small text helper
    src/main/resources
      templates   Thymeleaf pages, fragments/layout.html holds head, nav and footer
      static      css/wiki.css, js/admin-validation.js, js/register-validation.js,
                  images/wiki-logo.svg

## Tests

    mvn test

Twenty-three JUnit tests cover the login check (correct password, wrong
password, unknown user, blank input, hash not plain text), the article rules
(validation, create, update, delete, missing record), reader registration
(password hashing, mismatched passwords, duplicate username), and the preview
helper.

## Data model

One Category has many Articles; each Article belongs to exactly one Category.
The `articles` table holds a `category_id` foreign key. `Admin` and `User` are
separate tables so a reader account can never open the admin console. Entities
are mapped with JPA annotations and the tables are created by Hibernate on
start-up (`spring.jpa.hibernate.ddl-auto=update`).

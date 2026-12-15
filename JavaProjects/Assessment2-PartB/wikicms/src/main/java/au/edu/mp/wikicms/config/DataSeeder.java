package au.edu.mp.wikicms.config;

import au.edu.mp.wikicms.model.Article;
import au.edu.mp.wikicms.model.Category;
import au.edu.mp.wikicms.model.RegisterForm;
import au.edu.mp.wikicms.repository.AdminRepository;
import au.edu.mp.wikicms.repository.ArticleRepository;
import au.edu.mp.wikicms.repository.CategoryRepository;
import au.edu.mp.wikicms.repository.UserRepository;
import au.edu.mp.wikicms.service.AdminService;
import au.edu.mp.wikicms.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Fills an empty database with the two admin accounts and a few sample articles.
 *
 * <p>It runs once, at start-up, and only when the tables are empty, so articles
 * created during a demonstration are never wiped by a restart.</p>
 *
 * <p>Both passwords are stored as BCrypt hashes. The "1"/"1" account exists only
 * so the marker can sign in quickly; it would be deleted before this application
 * went anywhere near real users.</p>
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final AdminRepository adminRepository;
    private final CategoryRepository categoryRepository;
    private final ArticleRepository articleRepository;
    private final AdminService adminService;
    private final UserRepository userRepository;
    private final UserService userService;

    public DataSeeder(AdminRepository adminRepository,
                      CategoryRepository categoryRepository,
                      ArticleRepository articleRepository,
                      AdminService adminService,
                      UserRepository userRepository,
                      UserService userService) {
        this.adminRepository = adminRepository;
        this.categoryRepository = categoryRepository;
        this.articleRepository = articleRepository;
        this.adminService = adminService;
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedAdmins();
        seedUsers();
        seedContent();
    }

    /** One reader account so the user login can be demonstrated straight away. */
    private void seedUsers() {
        if (userRepository.count() > 0) {
            return;
        }
        RegisterForm form = new RegisterForm();
        form.setUsername("reader");
        form.setDisplayName("Reader");
        form.setPassword("123456");
        form.setConfirmPassword("123456");
        userService.register(form);
        log.info("Seeded user account: reader (password hashed with BCrypt).");
    }

    /** Two accounts: the student's own, and the 1/1 test account from the brief. */
    private void seedAdmins() {
        if (adminRepository.count() > 0) {
            return;
        }
        adminService.createAdmin("zhihan", "123", "Chen Zhihan");
        adminService.createAdmin("1", "1", "Test Admin");
        log.info("Seeded admin accounts: zhihan and 1 (both passwords hashed with BCrypt).");
    }

    /** Three categories and six articles, enough for the pages to look real. */
    private void seedContent() {
        if (categoryRepository.count() > 0) {
            return;
        }

        Category javaBasics = categoryRepository.save(new Category("Java Basics",
                "Classes, objects and the parts of the language we use every week."));
        Category springBoot = categoryRepository.save(new Category("Spring Boot",
                "Controllers, services, repositories and how a request travels through them."));
        Category studySkills = categoryRepository.save(new Category("Study Skills",
                "Small habits that made the weekly labs easier to finish on time."));

        articleRepository.save(new Article(
                "Getting Started with Java Classes",
                """
                The first lab had us write a class with three fields and one method, then \
                call it from main. What confused me was that the fields had no values until \
                an object existed. A class is only the shape; the values live in the object \
                you create with new.

                The compiler message "cannot find symbol" cost me twenty minutes. I had \
                typed the field name in main without creating an object first. Once I added \
                the object and called the getter on it, the program compiled and printed the \
                expected values. Since then I read that error as "this name does not exist in \
                this scope" rather than "the code is broken".
                """,
                javaBasics, "zhihan"));

        articleRepository.save(new Article(
                "Why We Use Constructors",
                """
                A constructor is the method that puts an object into a usable state. Without \
                one, every caller has to remember which setters to call and in what order, and \
                forgetting one leaves half an object behind.

                In the Week 4 workshop the difference was obvious. The version without a \
                constructor needed four lines before the object was safe to use; the version \
                with one needed a single line and could not be created in an invalid state. \
                Validation in the constructor also means the object is never wrong, instead of \
                being wrong until somebody notices.
                """,
                javaBasics, "zhihan"));

        articleRepository.save(new Article(
                "Reading a Spring MVC Request",
                """
                When the browser asks for /articles/3, four things happen in order. Tomcat \
                receives the request and hands it to the DispatcherServlet. The dispatcher asks \
                the handler mapping which controller method matches that path, and finds \
                detail(Long id). Spring binds the 3 out of the URL into the id parameter. The \
                method returns the name of a template, and Thymeleaf renders it with the data \
                the method put into the model.

                Understanding that chain is what makes debugging easier. A 404 means no method \
                matched, a 500 usually means the method matched but threw, and a blank page is \
                normally a template name that does not exist.
                """,
                springBoot, "zhihan"));

        articleRepository.save(new Article(
                "Splitting Work Between Controller and Service",
                """
                The controller should be thin: it reads the request, calls a service, and \
                chooses which page to show. The service holds the rules, for example that a title \
                needs at least five characters, or that a category name cannot be repeated.

                Keeping the rules in the service has a practical benefit. The same check runs \
                whether the data arrived from a web form, a test, or anything added later, so \
                there is one place to change and one place to test. The controller stops being a \
                place where logic quietly piles up.
                """,
                springBoot, "zhihan"));

        articleRepository.save(new Article(
                "A Study Plan That Survived Week 10",
                """
                The plan is deliberately small. Each week I write down the lab tasks on Monday, \
                do the reading on Tuesday, and leave Thursday for the parts that need the \
                computer. Friday is only for finishing whatever slipped.

                The rule that mattered most was to stop at a fixed time even when the code was \
                not working, and write one sentence about where I got stuck. The next morning \
                that sentence usually pointed straight at the problem. Sitting there for another \
                two hours rarely did.
                """,
                studySkills, "zhihan"));

        articleRepository.save(new Article(
                "Debugging With Breakpoints Instead of Print Statements",
                """
                Print statements tell you what you already suspected. A breakpoint tells you \
                what is actually in the variables. In VS Code, clicking left of the line number \
                and running the class in debug mode stops the program there, and the variables \
                panel shows every value in scope.

                The habit worth keeping is stepping over one line at a time and watching which \
                value changes. In the Week 6 exercise the loop counter was fine; the array index \
                was one too high. Ten seconds with the debugger found it after twenty minutes of \
                adding print statements had not.
                """,
                studySkills, "zhihan"));

        log.info("Seeded {} categories and {} sample articles.",
                categoryRepository.count(), articleRepository.count());
    }
}
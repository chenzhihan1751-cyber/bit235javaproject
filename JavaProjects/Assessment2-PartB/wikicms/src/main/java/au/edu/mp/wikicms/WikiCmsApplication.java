package au.edu.mp.wikicms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the wiki application.
 *
 * <p>Spring Boot starts Tomcat, scans this package for @Controller, @Service
 * and @Repository classes, and creates the database tables from the @Entity
 * classes on start-up.</p>
 *
 * @author Chen Zhihan (S1580887)
 */
@SpringBootApplication
public class WikiCmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(WikiCmsApplication.class, args);
    }
}
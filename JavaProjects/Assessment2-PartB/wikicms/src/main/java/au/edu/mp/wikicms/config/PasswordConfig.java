package au.edu.mp.wikicms.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Supplies the password encoder used by {@code AdminService}.
 *
 * <p>BCrypt is chosen because it is deliberately slow and it stores a random
 * salt inside every hash. A fast hash such as plain SHA-256 would let an
 * attacker who stole the table test billions of guesses per second; BCrypt is
 * tunable (strength 10 here means 2^10 rounds) so that guessing stays
 * expensive.</p>
 */
@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
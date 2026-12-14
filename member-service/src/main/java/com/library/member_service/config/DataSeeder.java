package com.library.member_service.config;

import com.library.member_service.domain.Role;
import com.library.member_service.domain.User;
import com.library.member_service.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;


@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final boolean enabled;

    public DataSeeder(UserRepository users, PasswordEncoder encoder,
                      @Value("${library.seed.enabled:true}") boolean enabled) {
        this.users = users;
        this.encoder = encoder;
        this.enabled = enabled;
    }

    @Override
    public void run(String... args) {
        if (!enabled || users.count() > 0) {
            return;
        }
        add("Library Admin", "admin@library.com", "Admin@123", Role.ADMIN);
        add("Library Librarian", "librarian@library.com", "Librarian@123", Role.LIBRARIAN);
        add("Test Member", "member@library.com", "Member@123", Role.MEMBER);
        log.info("Seeded {} demo accounts: admin@library.com, librarian@library.com, member@library.com", users.count());
    }

    private void add(String name, String email, String password, Role role) {
        users.save(new User(name, email, encoder.encode(password), role));
    }
}

package kz.narxoz.securecloud.config;

import kz.narxoz.securecloud.model.UserAccount;
import kz.narxoz.securecloud.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        createUserIfNotExists("viewer", "viewer123", "ROLE_VIEWER");
        createUserIfNotExists("editor", "editor123", "ROLE_EDITOR");
        createUserIfNotExists("admin", "admin123", "ROLE_ADMIN");
    }

    private void createUserIfNotExists(String username, String rawPassword, String role) {
        if (userRepository.findByUsername(username).isEmpty()) {
            userRepository.save(new UserAccount(
                    username,
                    passwordEncoder.encode(rawPassword),
                    role
            ));
        }
    }
}
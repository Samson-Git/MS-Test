package com.ms.backend.domain.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserInitializationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private static final Object[][] PREDEFINED_USERS = {
        {"u1", "Alice", "alice123"},
        {"u2", "Bob", "bob123"},
        {"u3", "Charlie", "charlie123"},
        {"u4", "Diana", "diana123"}
    };

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void initializeUsers() {
        log.info("Initializing predefined users...");

        for (Object[] userInfo : PREDEFINED_USERS) {
            String userId = (String) userInfo[0];
            String name = (String) userInfo[1];
            String password = (String) userInfo[2];

            if (!userRepository.existsByUserId(userId)) {
                User user = new User();
                user.setUserId(userId);
                user.setName(name);
                user.setPasswordHash(passwordEncoder.encode(password));

                userRepository.save(user);
                log.info("Created user: {} ({})", name, userId);
            } else {
                log.debug("User {} already exists, skipping", userId);
            }
        }

        log.info("User initialization completed");
    }
}

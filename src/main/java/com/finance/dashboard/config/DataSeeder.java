package com.finance.dashboard.config;

import com.finance.dashboard.entity.Role;
import com.finance.dashboard.entity.User;
import com.finance.dashboard.entity.UserStatus;
import com.finance.dashboard.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedUsers(UserRepository users) {
        return args -> {
            if (users.count() > 0) {
                return;
            }

            users.save(build("admin", "admin@finance.local", Role.ADMIN, UserStatus.ACTIVE));
            users.save(build("analyst", "analyst@finance.local", Role.ANALYST, UserStatus.ACTIVE));
            users.save(build("viewer", "viewer@finance.local", Role.VIEWER, UserStatus.ACTIVE));
            users.save(build("inactive-user", "inactive@finance.local", Role.VIEWER, UserStatus.INACTIVE));
        };
    }

    private User build(String username, String email, Role role, UserStatus status) {
        User u = new User();
        u.setUsername(username);
        u.setEmail(email);
        u.setRole(role);
        u.setStatus(status);
        return u;
    }
}

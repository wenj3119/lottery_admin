package com.lottery.admin.bootstrap;

import com.lottery.admin.user.entity.*;
import com.lottery.admin.user.repository.UserRepository;
import org.slf4j.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component @Profile("local")
public class DemoAdminInitializer implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DemoAdminInitializer.class);
    private final UserRepository users; private final PasswordEncoder encoder; private final String password;
    public DemoAdminInitializer(UserRepository users, PasswordEncoder encoder, @Value("${app.demo-admin-password:}") String password) { this.users = users; this.encoder = encoder; this.password = password; }
    @Override public void run(ApplicationArguments args) {
        if (password == null || password.isBlank()) { log.warn("DEMO_ADMIN_PASSWORD is not set; demo admin was not initialized"); return; }
        if (users.existsByUsername("admin")) return;
        UserEntity admin = new UserEntity(); admin.setUsername("admin"); admin.setPhone("13900000000"); admin.setPasswordHash(encoder.encode(password)); admin.setNickname("Demo Admin"); admin.setRole(UserRole.PLATFORM_ADMIN); admin.setStatus(UserStatus.ACTIVE); admin.setTokenVersion(0); users.save(admin); log.info("Demo admin initialized username=admin");
    }
}

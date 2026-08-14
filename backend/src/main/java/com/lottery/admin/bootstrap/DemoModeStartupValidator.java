package com.lottery.admin.bootstrap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DemoModeStartupValidator implements ApplicationRunner {
    private final boolean demoMode;

    public DemoModeStartupValidator(@Value("${app.demo-mode:false}") boolean demoMode) {
        this.demoMode = demoMode;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!demoMode) {
            throw new IllegalStateException("lottery_admin only supports DEMO_MODE=true");
        }
    }
}

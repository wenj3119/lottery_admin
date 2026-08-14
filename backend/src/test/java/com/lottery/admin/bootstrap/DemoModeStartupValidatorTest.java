package com.lottery.admin.bootstrap;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DemoModeStartupValidatorTest {
    @Test
    void rejectsNonDemoMode() {
        DemoModeStartupValidator validator = new DemoModeStartupValidator(false);
        assertThrows(IllegalStateException.class, () -> validator.run(null));
    }
}

package org.example.okanetransfert.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class SchedulingConfig {
    /*
     * This configuration enables scheduled tasks in the application.
     * It allows methods annotated with @Scheduled to run automatically.
     */
}
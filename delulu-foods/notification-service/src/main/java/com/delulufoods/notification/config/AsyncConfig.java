package com.delulufoods.notification.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Async configuration for notification-service.
 *
 * Email sending runs in a separate thread pool so the calling thread
 * is never blocked waiting for SMTP delivery.
 *
 * Pool sizing (for a mid-scale food app):
 *   - Core threads: 5  (always alive, ready to handle bursts)
 *   - Max threads: 20  (scale up under heavy load e.g. promotional blasts)
 *   - Queue: 500        (buffer for spikes)
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean(name = "emailTaskExecutor")
    public Executor emailTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(500);
        executor.setThreadNamePrefix("email-async-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }
}

package com.final_project.movie_library.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean(name = "ratingExecutor")
    public Executor ratingExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);       // how many threads sit ready
        executor.setMaxPoolSize(5);        // ceiling if busy
        executor.setQueueCapacity(50);      // how many tasks can wait
        executor.setThreadNamePrefix("rating-enrich-");
        executor.initialize();
        return executor;
    }
}
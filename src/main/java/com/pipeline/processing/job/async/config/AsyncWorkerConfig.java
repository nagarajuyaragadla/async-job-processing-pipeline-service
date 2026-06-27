package com.pipeline.processing.job.async.config;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@EnableConfigurationProperties(JobPipelineProperties.class)
public class AsyncWorkerConfig {

	@Bean(destroyMethod = "shutdown")
	ExecutorService jobWorkerExecutor(JobPipelineProperties properties) {
		int poolSize = Math.max(1, properties.getWorkerPoolSize());
		AtomicInteger counter = new AtomicInteger();
		ThreadFactory factory = runnable -> {
			Thread thread = new Thread(runnable);
			thread.setName("job-worker-" + counter.incrementAndGet());
			thread.setDaemon(true);
			return thread;
		};
		return Executors.newFixedThreadPool(poolSize, factory);
	}
}

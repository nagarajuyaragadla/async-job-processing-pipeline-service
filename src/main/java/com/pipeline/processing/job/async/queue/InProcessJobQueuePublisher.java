package com.pipeline.processing.job.async.queue;

import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "job.pipeline.dispatcher", havingValue = "in-process", matchIfMissing = true)
public class InProcessJobQueuePublisher implements JobQueuePublisher {

	private static final Logger log = LoggerFactory.getLogger(InProcessJobQueuePublisher.class);

	private final BlockingQueue<UUID> queue = new LinkedBlockingQueue<>();
	private final ConcurrentHashMap.KeySetView<UUID, Boolean> scheduled = ConcurrentHashMap.newKeySet();

	@Override
	public void publish(UUID jobId) {
		if (scheduled.add(jobId)) {
			boolean offered = queue.offer(jobId);
			if (!offered) {
				scheduled.remove(jobId);
				log.warn("Failed to enqueue job {} for in-process dispatch", jobId);
			}
		}
	}

	public UUID take() throws InterruptedException {
		UUID jobId = queue.take();
		scheduled.remove(jobId);
		return jobId;
	}

	public int depth() {
		return queue.size();
	}

	public int scheduledCount() {
		return scheduled.size();
	}
}

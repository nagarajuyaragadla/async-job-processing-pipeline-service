package com.pipeline.processing.job.async.worker;

import java.util.UUID;
import java.util.concurrent.ExecutorService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.pipeline.processing.job.async.config.JobPipelineProperties;
import com.pipeline.processing.job.async.queue.InProcessJobQueuePublisher;
import com.pipeline.processing.job.async.repository.JobRepository;
import com.pipeline.processing.job.async.service.JobExecutionService;

@Component
@ConditionalOnProperty(name = "job.pipeline.dispatcher", havingValue = "in-process", matchIfMissing = true)
public class InProcessJobWorker {

	private static final Logger log = LoggerFactory.getLogger(InProcessJobWorker.class);

	private final InProcessJobQueuePublisher queue;
	private final JobExecutionService executionService;
	private final JobRepository jobRepository;
	private final ExecutorService jobWorkerExecutor;
	private final JobPipelineProperties properties;

	public InProcessJobWorker(
			InProcessJobQueuePublisher queue,
			JobExecutionService executionService,
			JobRepository jobRepository,
			ExecutorService jobWorkerExecutor,
			JobPipelineProperties properties) {
		this.queue = queue;
		this.executionService = executionService;
		this.jobRepository = jobRepository;
		this.jobWorkerExecutor = jobWorkerExecutor;
		this.properties = properties;
	}

	@EventListener(ApplicationReadyEvent.class)
	public void startWorkers() {
		int poolSize = Math.max(1, properties.getWorkerPoolSize());
		for (int i = 0; i < poolSize; i++) {
			jobWorkerExecutor.submit(this::workerLoop);
		}
		log.info("Started {} in-process job worker thread(s)", poolSize);
	}

	private void workerLoop() {
		while (!Thread.currentThread().isInterrupted()) {
			try {
				UUID jobId = queue.take();
				executionService.processJob(jobId);
			}
			catch (InterruptedException ex) {
				Thread.currentThread().interrupt();
				break;
			}
			catch (Exception ex) {
				log.error("Unexpected error in job worker loop", ex);
			}
		}
	}

	@Scheduled(fixedDelayString = "${job.pipeline.poll-interval-ms:500}")
	public void recoverQueuedJobs() {
		jobRepository.findTop100ByStatusOrderByPriorityWeightDescCreatedAtAsc(
				com.pipeline.processing.job.async.util.JobStatus.QUEUED).stream()
				.map(job -> job.getId())
				.forEach(queue::publish);
	}
}

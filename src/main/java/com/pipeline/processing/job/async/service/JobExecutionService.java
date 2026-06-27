package com.pipeline.processing.job.async.service;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pipeline.processing.job.async.entity.DeadLetterEntry;
import com.pipeline.processing.job.async.entity.JobEntity;
import com.pipeline.processing.job.async.handler.JobHandlerRegistry;
import com.pipeline.processing.job.async.queue.JobQueuePublisher;
import com.pipeline.processing.job.async.worker.KafkaJobConsumer;
import com.pipeline.processing.job.async.repository.DeadLetterRepository;
import com.pipeline.processing.job.async.repository.JobRepository;
import com.pipeline.processing.job.async.util.JobStatus;

@Service
public class JobExecutionService {

	private static final Logger log = LoggerFactory.getLogger(JobExecutionService.class);

	private final JobRepository jobRepository;
	private final DeadLetterRepository deadLetterRepository;
	private final JobHandlerRegistry handlerRegistry;
	private final ObjectMapper objectMapper;
	private final JobQueuePublisher queuePublisher;
	private final KafkaJobConsumer kafkaJobConsumer;

	public JobExecutionService(
			JobRepository jobRepository,
			DeadLetterRepository deadLetterRepository,
			JobHandlerRegistry handlerRegistry,
			ObjectMapper objectMapper,
			JobQueuePublisher queuePublisher,
			ObjectProvider<KafkaJobConsumer> kafkaJobConsumerProvider) {
		this.jobRepository = jobRepository;
		this.deadLetterRepository = deadLetterRepository;
		this.handlerRegistry = handlerRegistry;
		this.objectMapper = objectMapper;
		this.queuePublisher = queuePublisher;
		this.kafkaJobConsumer = kafkaJobConsumerProvider.getIfAvailable();
	}

	@Transactional
	public void processJob(UUID jobId) {
		JobEntity job = jobRepository.findById(jobId).orElse(null);
		if (job == null) {
			log.warn("Job {} not found, skipping execution", jobId);
			return;
		}
		if (job.getStatus() != JobStatus.QUEUED) {
			log.debug("Job {} is in state {}, skipping", jobId, job.getStatus());
			return;
		}

		int claimed = jobRepository.updateStatusIfExpected(jobId, JobStatus.QUEUED, JobStatus.RUNNING);
		if (claimed == 0) {
			return;
		}

		job = jobRepository.findById(jobId).orElseThrow();
		job.setAttemptCount(job.getAttemptCount() + 1);
		job.setStartedAt(Instant.now());
		job.setLastError(null);
		jobRepository.save(job);

		executeAttempt(job);
	}

	private void executeAttempt(JobEntity job) {
		try {
			JsonNode payload = objectMapper.readTree(job.getPayload());
			JsonNode result = runWithTimeout(payload, job.getTimeoutPerAttemptMs());
			markSucceeded(job, result);
		}
		catch (Exception ex) {
			handleFailure(job, ex);
		}
	}

	private JsonNode runWithTimeout(JsonNode payload, long timeoutMs) throws Exception {
		CompletableFuture<JsonNode> future = CompletableFuture.supplyAsync(() -> {
			try {
				return handlerRegistry.execute(payload);
			}
			catch (Exception ex) {
				throw new RuntimeException(ex);
			}
		});

		try {
			return future.get(timeoutMs, TimeUnit.MILLISECONDS);
		}
		catch (TimeoutException ex) {
			future.cancel(true);
			throw new TimeoutException("Job attempt timed out after " + timeoutMs + "ms");
		}
		catch (Exception ex) {
			Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
			if (cause instanceof Exception exception) {
				throw exception;
			}
			throw ex;
		}
	}

	private void markSucceeded(JobEntity job, JsonNode result) {
		try {
			job.setResultPayload(objectMapper.writeValueAsString(result));
		}
		catch (Exception ex) {
			job.setResultPayload(result.toString());
		}
		job.setStatus(JobStatus.SUCCEEDED);
		job.setCompletedAt(Instant.now());
		job.setLastError(null);
		jobRepository.save(job);
		log.info("Job {} succeeded on attempt {}", job.getId(), job.getAttemptCount());
	}

	private void handleFailure(JobEntity job, Exception ex) {
		String errorMessage = rootMessage(ex);
		job.setLastError(errorMessage);
		log.warn("Job {} failed on attempt {}: {}", job.getId(), job.getAttemptCount(), errorMessage);

		if (job.getAttemptCount() < job.getMaxRetries() + 1) {
			requeue(job);
			return;
		}

		moveToDeadLetter(job, errorMessage);
	}

	private void requeue(JobEntity job) {
		job.setStatus(JobStatus.QUEUED);
		job.setStartedAt(null);
		jobRepository.save(job);
		queuePublisher.publish(job.getId());
		log.info("Job {} requeued for retry (attempt {}/{})", job.getId(), job.getAttemptCount(),
				job.getMaxRetries() + 1);
	}

	private void moveToDeadLetter(JobEntity job, String errorMessage) {
		job.setStatus(JobStatus.DEAD_LETTERED);
		job.setCompletedAt(Instant.now());
		jobRepository.save(job);

		DeadLetterEntry entry = new DeadLetterEntry();
		entry.setId(UUID.randomUUID());
		entry.setJobId(job.getId());
		entry.setPayload(job.getPayload());
		entry.setAttemptCount(job.getAttemptCount());
		entry.setLastError(errorMessage);
		deadLetterRepository.save(entry);

		publishDeadLetterEvent(job.getId(), errorMessage);
		log.error("Job {} moved to dead letter store after {} attempts", job.getId(), job.getAttemptCount());
	}

	private void publishDeadLetterEvent(UUID jobId, String errorMessage) {
		if (kafkaJobConsumer != null) {
			kafkaJobConsumer.publishToDlq(jobId, errorMessage);
		}
	}

	private String rootMessage(Throwable ex) {
		Throwable current = ex;
		while (current.getCause() != null) {
			current = current.getCause();
		}
		return current.getMessage() != null ? current.getMessage() : current.getClass().getSimpleName();
	}
}

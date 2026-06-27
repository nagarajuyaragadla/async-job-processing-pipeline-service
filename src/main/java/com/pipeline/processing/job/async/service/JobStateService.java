package com.pipeline.processing.job.async.service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pipeline.processing.job.async.util.JobStatus;
import com.pipeline.processing.job.async.entity.DeadLetterEntry;
import com.pipeline.processing.job.async.entity.JobEntity;
import com.pipeline.processing.job.async.repository.DeadLetterRepository;
import com.pipeline.processing.job.async.repository.JobRepository;

@Service
public class JobStateService {

	public record ClaimedJob(UUID id, String payload, long timeoutPerAttemptMs, int attemptCount, int maxRetries) {
	}

	private final JobRepository jobRepository;
	private final DeadLetterRepository deadLetterRepository;
	private final ObjectMapper objectMapper;

	public JobStateService(
			JobRepository jobRepository,
			DeadLetterRepository deadLetterRepository,
			ObjectMapper objectMapper) {
		this.jobRepository = jobRepository;
		this.deadLetterRepository = deadLetterRepository;
		this.objectMapper = objectMapper;
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public Optional<ClaimedJob> tryClaim(UUID jobId) {
		JobEntity job = jobRepository.findById(jobId).orElse(null);
		if (job == null || job.getStatus() != JobStatus.QUEUED) {
			return Optional.empty();
		}

		int claimed = jobRepository.updateStatusIfExpected(jobId, JobStatus.QUEUED, JobStatus.RUNNING);
		if (claimed == 0) {
			return Optional.empty();
		}

		job = jobRepository.findById(jobId).orElseThrow();
		job.setAttemptCount(job.getAttemptCount() + 1);
		job.setStartedAt(Instant.now());
		job.setLastError(null);
		jobRepository.save(job);

		return Optional.of(new ClaimedJob(
				job.getId(),
				job.getPayload(),
				job.getTimeoutPerAttemptMs(),
				job.getAttemptCount(),
				job.getMaxRetries()));
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void markSucceeded(UUID jobId, JsonNode result) {
		JobEntity job = jobRepository.findById(jobId).orElseThrow();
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
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public boolean requeue(UUID jobId, String errorMessage) {
		JobEntity job = jobRepository.findById(jobId).orElse(null);
		if (job == null || job.getStatus() != JobStatus.RUNNING) {
			return false;
		}
		if (job.getAttemptCount() >= job.getMaxRetries() + 1) {
			return false;
		}
		job.setLastError(errorMessage);
		job.setStatus(JobStatus.QUEUED);
		job.setStartedAt(null);
		jobRepository.save(job);
		return true;
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void moveToDeadLetter(UUID jobId, String errorMessage) {
		JobEntity job = jobRepository.findById(jobId).orElseThrow();
		job.setLastError(errorMessage);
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
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
	public Optional<JobEntity> findJob(UUID jobId) {
		return jobRepository.findById(jobId);
	}
}

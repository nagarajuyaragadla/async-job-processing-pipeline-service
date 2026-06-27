package com.pipeline.processing.job.async.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pipeline.processing.job.async.dto.JobSubmitRequest;
import com.pipeline.processing.job.async.dto.JobSubmitResponse;
import com.pipeline.processing.job.async.entity.JobEntity;
import com.pipeline.processing.job.async.queue.JobQueuePublisher;
import com.pipeline.processing.job.async.repository.JobRepository;
import com.pipeline.processing.job.async.util.JobStatus;

@Service
public class JobSubmissionService {

	private final JobRepository jobRepository;
	private final JobQueuePublisher queuePublisher;
	private final ObjectMapper objectMapper;

	public JobSubmissionService(
			JobRepository jobRepository,
			JobQueuePublisher queuePublisher,
			ObjectMapper objectMapper) {
		this.jobRepository = jobRepository;
		this.queuePublisher = queuePublisher;
		this.objectMapper = objectMapper;
	}

	@Transactional
	public JobSubmitResponse submit(JobSubmitRequest request) {
		JobEntity job = new JobEntity();
		job.setId(UUID.randomUUID());
		job.setPayload(writePayload(request));
		job.setPriority(request.priority());
		job.setMaxRetries(request.maxRetries());
		job.setTimeoutPerAttemptMs(request.timeoutPerAttemptMs());
		job.setStatus(JobStatus.QUEUED);
		job.setAttemptCount(0);

		jobRepository.save(job);

		UUID jobId = job.getId();
		dispatchAfterCommit(jobId);

		return new JobSubmitResponse(jobId, JobStatus.QUEUED.name());
	}

	private void dispatchAfterCommit(UUID jobId) {
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
				@Override
				public void afterCommit() {
					queuePublisher.publish(jobId);
				}
			});
		}
		else {
			queuePublisher.publish(jobId);
		}
	}

	private String writePayload(JobSubmitRequest request) {
		try {
			return objectMapper.writeValueAsString(request.payload());
		}
		catch (Exception ex) {
			throw new IllegalArgumentException("Unable to serialize job payload", ex);
		}
	}
}

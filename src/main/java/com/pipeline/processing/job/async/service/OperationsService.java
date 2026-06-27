package com.pipeline.processing.job.async.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pipeline.processing.job.async.dto.DrainResponse;
import com.pipeline.processing.job.async.dto.QueueDepthResponse;
import com.pipeline.processing.job.async.entity.JobEntity;
import com.pipeline.processing.job.async.exception.InvalidJobStateException;
import com.pipeline.processing.job.async.exception.JobNotFoundException;
import com.pipeline.processing.job.async.queue.InProcessJobQueuePublisher;
import com.pipeline.processing.job.async.repository.JobRepository;
import com.pipeline.processing.job.async.util.JobStatus;

@Service
public class OperationsService {

	private final JobRepository jobRepository;
	private final InProcessJobQueuePublisher inProcessQueue;

	public OperationsService(JobRepository jobRepository,
			org.springframework.beans.factory.ObjectProvider<InProcessJobQueuePublisher> inProcessQueueProvider) {
		this.jobRepository = jobRepository;
		this.inProcessQueue = inProcessQueueProvider.getIfAvailable();
	}

	@Transactional(readOnly = true)
	public QueueDepthResponse getQueueDepth() {
		long queued = jobRepository.countByStatus(JobStatus.QUEUED);
		long running = jobRepository.countByStatus(JobStatus.RUNNING);
		long succeeded = jobRepository.countByStatus(JobStatus.SUCCEEDED);
		long failed = jobRepository.countByStatus(JobStatus.FAILED);
		long deadLettered = jobRepository.countByStatus(JobStatus.DEAD_LETTERED);
		long cancelled = jobRepository.countByStatus(JobStatus.CANCELLED);
		long inMemoryDepth = inProcessQueue != null ? inProcessQueue.depth() : 0;

		return new QueueDepthResponse(
				queued,
				running,
				succeeded,
				failed,
				deadLettered,
				cancelled,
				queued + inMemoryDepth);
	}

	@Transactional
	public DrainResponse drainQueue() {
		List<com.pipeline.processing.job.async.entity.JobEntity> queued =
				jobRepository.findByStatus(JobStatus.QUEUED);
		Instant now = Instant.now();
		for (var job : queued) {
			job.setStatus(JobStatus.CANCELLED);
			job.setCompletedAt(now);
		}
		jobRepository.saveAll(queued);
		return new DrainResponse(queued.size(), "Cancelled " + queued.size() + " queued job(s)");
	}

	@Transactional
	public JobStatus cancelJob(UUID jobId) {
		JobEntity job = jobRepository.findById(jobId).orElseThrow(() -> new JobNotFoundException(jobId));
		if (job.getStatus() != JobStatus.QUEUED) {
			throw new InvalidJobStateException(
					"Only queued jobs can be cancelled; current state is " + job.getStatus());
		}
		job.setStatus(JobStatus.CANCELLED);
		job.setCompletedAt(Instant.now());
		jobRepository.save(job);
		return job.getStatus();
	}
}

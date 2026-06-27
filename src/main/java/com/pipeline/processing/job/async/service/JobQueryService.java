package com.pipeline.processing.job.async.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pipeline.processing.job.async.dto.JobStatusResponse;
import com.pipeline.processing.job.async.entity.JobEntity;
import com.pipeline.processing.job.async.exception.JobNotFoundException;
import com.pipeline.processing.job.async.repository.JobRepository;

@Service
public class JobQueryService {

	private final JobRepository jobRepository;
	private final ObjectMapper objectMapper;

	public JobQueryService(JobRepository jobRepository, ObjectMapper objectMapper) {
		this.jobRepository = jobRepository;
		this.objectMapper = objectMapper;
	}

	@Transactional(readOnly = true)
	public JobStatusResponse getStatus(UUID jobId) {
		JobEntity job = jobRepository.findById(jobId).orElseThrow(() -> new JobNotFoundException(jobId));
		return toResponse(job);
	}

	private JobStatusResponse toResponse(JobEntity job) {
		JsonNode result = null;
		if (job.getResultPayload() != null) {
			try {
				result = objectMapper.readTree(job.getResultPayload());
			}
			catch (Exception ex) {
				result = objectMapper.getNodeFactory().textNode(job.getResultPayload());
			}
		}

		return new JobStatusResponse(
				job.getId().toString(),
				job.getStatus(),
				job.getPriority(),
				job.getAttemptCount(),
				job.getMaxRetries(),
				job.getTimeoutPerAttemptMs(),
				job.getLastError(),
				result,
				job.getCreatedAt(),
				job.getUpdatedAt(),
				job.getStartedAt(),
				job.getCompletedAt());
	}
}

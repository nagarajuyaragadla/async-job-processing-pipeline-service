package com.pipeline.processing.job.async.dto;

import java.time.Instant;

import com.fasterxml.jackson.databind.JsonNode;
import com.pipeline.processing.job.async.util.JobPriority;
import com.pipeline.processing.job.async.util.JobStatus;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Full job lifecycle snapshot")
public record JobStatusResponse(
		@Schema(description = "Job identifier", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
		String jobId,
		@Schema(description = "Current lifecycle state", example = "SUCCEEDED")
		JobStatus status,
		@Schema(description = "Scheduling priority", example = "HIGH")
		JobPriority priority,
		@Schema(description = "Number of execution attempts so far", example = "1")
		int attemptCount,
		@Schema(description = "Configured maximum retries", example = "3")
		int maxRetries,
		@Schema(description = "Configured per-attempt timeout in ms", example = "30000")
		long timeoutPerAttemptMs,
		@Schema(description = "Error message from the last failed attempt", example = "Simulated job failure", nullable = true)
		String lastError,
		@Schema(description = "Handler result payload (present when SUCCEEDED)", nullable = true)
		JsonNode resultPayload,
		@Schema(description = "When the job was created")
		Instant createdAt,
		@Schema(description = "When the job record was last updated")
		Instant updatedAt,
		@Schema(description = "When the current/last attempt started", nullable = true)
		Instant startedAt,
		@Schema(description = "When the job reached a terminal state", nullable = true)
		Instant completedAt) {
}

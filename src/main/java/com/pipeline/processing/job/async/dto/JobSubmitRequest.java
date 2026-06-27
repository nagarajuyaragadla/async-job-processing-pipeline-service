package com.pipeline.processing.job.async.dto;

import com.fasterxml.jackson.databind.JsonNode;
import com.pipeline.processing.job.async.util.JobPriority;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Request body for submitting a new job")
public record JobSubmitRequest(
		@NotNull(message = "payload is required")
		@Schema(
				description = "Arbitrary JSON payload passed to the job handler. Use `type` to select a handler (default: `default`).",
				example = "{\"action\":\"echo\",\"message\":\"hello\"}")
		JsonNode payload,

		@Schema(description = "Scheduling priority (higher priority jobs run first)", example = "NORMAL", defaultValue = "NORMAL")
		JobPriority priority,

		@Min(value = 0, message = "maxRetries must be >= 0")
		@Max(value = 20, message = "maxRetries must be <= 20")
		@Schema(description = "Number of retries after the first failed attempt", example = "3", defaultValue = "3")
		Integer maxRetries,

		@Min(value = 100, message = "timeoutPerAttemptMs must be >= 100")
		@Max(value = 600_000, message = "timeoutPerAttemptMs must be <= 600000")
		@Schema(description = "Per-attempt execution timeout in milliseconds", example = "30000", defaultValue = "30000")
		Long timeoutPerAttemptMs) {

	public JobSubmitRequest {
		if (priority == null) {
			priority = JobPriority.NORMAL;
		}
		if (maxRetries == null) {
			maxRetries = 3;
		}
		if (timeoutPerAttemptMs == null) {
			timeoutPerAttemptMs = 30_000L;
		}
	}
}

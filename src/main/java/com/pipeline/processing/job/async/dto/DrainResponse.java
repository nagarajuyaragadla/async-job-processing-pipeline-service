package com.pipeline.processing.job.async.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Result of draining the job queue")
public record DrainResponse(
		@Schema(description = "Number of queued jobs cancelled", example = "12")
		long cancelledCount,
		@Schema(description = "Human-readable summary", example = "Cancelled 12 queued job(s)")
		String message) {
}

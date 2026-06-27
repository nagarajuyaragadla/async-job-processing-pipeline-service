package com.pipeline.processing.job.async.dto;

import java.time.Instant;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Standard API error response")
public record ApiErrorResponse(
		@Schema(description = "Machine-readable error code", example = "JOB_NOT_FOUND")
		String errorCode,
		@Schema(description = "Human-readable error message", example = "Job not found: 3fa85f64-5717-4562-b3fc-2c963f66afa6")
		String message,
		@Schema(description = "HTTP status code", example = "404")
		int status,
		@Schema(description = "When the error occurred")
		Instant timestamp,
		@Schema(description = "Field-level validation errors (present for 400 responses)", nullable = true)
		List<FieldErrorDetail> fieldErrors) {

	@Schema(description = "Validation error for a single request field")
	public record FieldErrorDetail(
			@Schema(description = "Field name", example = "maxRetries")
			String field,
			@Schema(description = "Validation message", example = "maxRetries must be >= 0")
			String message) {
	}
}

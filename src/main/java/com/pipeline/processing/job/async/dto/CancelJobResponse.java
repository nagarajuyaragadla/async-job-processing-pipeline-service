package com.pipeline.processing.job.async.dto;

import com.pipeline.processing.job.async.util.JobStatus;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response after cancelling a queued job")
public record CancelJobResponse(
		@Schema(description = "Cancelled job identifier", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
		String jobId,
		@Schema(description = "Updated job status", example = "CANCELLED")
		JobStatus status) {
}

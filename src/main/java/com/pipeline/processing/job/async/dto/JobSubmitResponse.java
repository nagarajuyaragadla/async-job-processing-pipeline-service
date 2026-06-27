package com.pipeline.processing.job.async.dto;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Immediate response after job submission")
public record JobSubmitResponse(
		@Schema(description = "Unique job identifier for status polling", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
		UUID jobId,
		@Schema(description = "Initial job status", example = "QUEUED")
		String status) {
}

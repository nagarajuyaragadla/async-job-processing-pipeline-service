package com.pipeline.processing.job.async.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Queue depth broken down by job status")
public record QueueDepthResponse(
		@Schema(description = "Jobs waiting to be picked up", example = "5")
		long queued,
		@Schema(description = "Jobs currently executing", example = "2")
		long running,
		@Schema(description = "Jobs completed successfully", example = "100")
		long succeeded,
		@Schema(description = "Jobs in failed state", example = "0")
		long failed,
		@Schema(description = "Jobs moved to dead letter store", example = "3")
		long deadLettered,
		@Schema(description = "Jobs cancelled by operator", example = "1")
		long cancelled,
		@Schema(description = "Queued count plus in-memory dispatch queue depth", example = "7")
		long totalPending) {
}

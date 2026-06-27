package com.pipeline.processing.job.async.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.pipeline.processing.job.async.dto.ApiErrorResponse;
import com.pipeline.processing.job.async.dto.CancelJobResponse;
import com.pipeline.processing.job.async.dto.DrainResponse;
import com.pipeline.processing.job.async.dto.QueueDepthResponse;
import com.pipeline.processing.job.async.service.OperationsService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/operations")
@Tag(name = "Operations", description = "Queue visibility and operational controls")
public class OperationsController {

	private final OperationsService operationsService;

	public OperationsController(OperationsService operationsService) {
		this.operationsService = operationsService;
	}

	@Operation(
			summary = "Get queue depth",
			description = "Returns job counts grouped by status plus total pending (queued + in-memory dispatch queue).")
	@ApiResponse(responseCode = "200", description = "Queue depth snapshot",
			content = @Content(schema = @Schema(implementation = QueueDepthResponse.class)))
	@GetMapping("/queue-depth")
	public QueueDepthResponse queueDepth() {
		return operationsService.getQueueDepth();
	}

	@Operation(
			summary = "Drain the queue",
			description = "Cancels all jobs currently in QUEUED status. Running jobs are not affected.")
	@ApiResponse(responseCode = "200", description = "Drain completed",
			content = @Content(schema = @Schema(implementation = DrainResponse.class)))
	@GetMapping("/drain")
	public DrainResponse drainQueue() {
		return operationsService.drainQueue();
	}

	@Operation(
			summary = "Cancel a queued job",
			description = "Cancels a single job that is still in QUEUED status. Returns 409 if the job is already running or terminal.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Job cancelled",
					content = @Content(schema = @Schema(implementation = CancelJobResponse.class))),
			@ApiResponse(responseCode = "404", description = "Job not found",
					content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
			@ApiResponse(responseCode = "409", description = "Job is not in a cancellable state",
					content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
	})
	@DeleteMapping("/jobs/{jobId}")
	@ResponseStatus(HttpStatus.OK)
	public CancelJobResponse cancelJob(
			@Parameter(description = "Job UUID to cancel", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
			@PathVariable UUID jobId) {
		var status = operationsService.cancelJob(jobId);
		return new CancelJobResponse(jobId.toString(), status);
	}
}

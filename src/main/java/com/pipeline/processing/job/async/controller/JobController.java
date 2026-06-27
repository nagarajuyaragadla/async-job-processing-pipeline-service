package com.pipeline.processing.job.async.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pipeline.processing.job.async.dto.ApiErrorResponse;
import com.pipeline.processing.job.async.dto.JobStatusResponse;
import com.pipeline.processing.job.async.dto.JobSubmitRequest;
import com.pipeline.processing.job.async.dto.JobSubmitResponse;
import com.pipeline.processing.job.async.service.JobQueryService;
import com.pipeline.processing.job.async.service.JobSubmissionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/jobs")
@Tag(name = "Jobs", description = "Submit jobs and query lifecycle status")
public class JobController {

	private final JobSubmissionService submissionService;
	private final JobQueryService queryService;

	public JobController(JobSubmissionService submissionService, JobQueryService queryService) {
		this.submissionService = submissionService;
		this.queryService = queryService;
	}

	@Operation(
			summary = "Submit a job",
			description = """
					Accepts a JSON payload and scheduling parameters. Returns a job ID immediately \
					with HTTP 202 — processing is decoupled from the HTTP response.""")
	@ApiResponses({
			@ApiResponse(responseCode = "202", description = "Job accepted and queued",
					content = @Content(schema = @Schema(implementation = JobSubmitResponse.class))),
			@ApiResponse(responseCode = "400", description = "Validation error",
					content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
	})
	@PostMapping
	public ResponseEntity<JobSubmitResponse> submitJob(@Valid @RequestBody JobSubmitRequest request) {
		JobSubmitResponse response = submissionService.submit(request);
		return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
	}

	@Operation(
			summary = "Get job status",
			description = "Returns the current lifecycle state, attempt count, last error, and result payload for a job.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Job found",
					content = @Content(schema = @Schema(implementation = JobStatusResponse.class))),
			@ApiResponse(responseCode = "404", description = "Job not found",
					content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
	})
	@GetMapping("/{jobId}")
	public JobStatusResponse getJobStatus(
			@Parameter(description = "Job UUID returned from submission", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
			@PathVariable UUID jobId) {
		return queryService.getStatus(jobId);
	}
}

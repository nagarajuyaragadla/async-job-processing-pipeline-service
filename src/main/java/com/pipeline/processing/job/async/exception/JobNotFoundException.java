package com.pipeline.processing.job.async.exception;

import java.util.UUID;

import org.springframework.http.HttpStatus;

public class JobNotFoundException extends ApiException {

	public JobNotFoundException(UUID jobId) {
		super(ErrorCode.JOB_NOT_FOUND, HttpStatus.NOT_FOUND, "Job not found: " + jobId);
	}
}

package com.pipeline.processing.job.async.exception;

import org.springframework.http.HttpStatus;

public class InvalidJobStateException extends ApiException {

	public InvalidJobStateException(String message) {
		super(ErrorCode.INVALID_JOB_STATE, HttpStatus.CONFLICT, message);
	}
}

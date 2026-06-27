package com.pipeline.processing.job.async.exception;

public enum ErrorCode {
	VALIDATION_ERROR("VALIDATION_ERROR"),
	JOB_NOT_FOUND("JOB_NOT_FOUND"),
	INVALID_JOB_STATE("INVALID_JOB_STATE"),
	INTERNAL_ERROR("INTERNAL_ERROR"),
	CONFLICT("CONFLICT");

	private final String code;

	ErrorCode(String code) {
		this.code = code;
	}

	public String getCode() {
		return code;
	}
}

package com.pipeline.processing.job.async.util;

public enum JobStatus {
	QUEUED,
	RUNNING,
	SUCCEEDED,
	FAILED,
	DEAD_LETTERED,
	CANCELLED
}

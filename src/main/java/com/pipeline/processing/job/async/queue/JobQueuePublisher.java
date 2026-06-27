package com.pipeline.processing.job.async.queue;

import java.util.UUID;

public interface JobQueuePublisher {

	void publish(UUID jobId);
}

package com.pipeline.processing.job.async.queue;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.pipeline.processing.job.async.config.JobPipelineProperties;

@Component
@ConditionalOnProperty(name = "job.pipeline.dispatcher", havingValue = "kafka")
public class KafkaJobQueuePublisher implements JobQueuePublisher {

	private static final Logger log = LoggerFactory.getLogger(KafkaJobQueuePublisher.class);

	private final KafkaTemplate<String, String> kafkaTemplate;
	private final JobPipelineProperties properties;

	public KafkaJobQueuePublisher(KafkaTemplate<String, String> kafkaTemplate, JobPipelineProperties properties) {
		this.kafkaTemplate = kafkaTemplate;
		this.properties = properties;
	}

	@Override
	public void publish(UUID jobId) {
		kafkaTemplate.send(properties.getKafka().getTopic(), jobId.toString(), jobId.toString())
				.whenComplete((result, ex) -> {
					if (ex != null) {
						log.error("Failed to publish job {} to Kafka", jobId, ex);
					}
				});
	}
}

package com.pipeline.processing.job.async.worker;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.pipeline.processing.job.async.config.JobPipelineProperties;
import com.pipeline.processing.job.async.service.JobExecutionService;

@Component
@ConditionalOnProperty(name = "job.pipeline.dispatcher", havingValue = "kafka")
public class KafkaJobConsumer {

	private static final Logger log = LoggerFactory.getLogger(KafkaJobConsumer.class);

	private final JobExecutionService executionService;
	private final KafkaTemplate<String, String> kafkaTemplate;
	private final JobPipelineProperties properties;

	public KafkaJobConsumer(
			JobExecutionService executionService,
			KafkaTemplate<String, String> kafkaTemplate,
			JobPipelineProperties properties) {
		this.executionService = executionService;
		this.kafkaTemplate = kafkaTemplate;
		this.properties = properties;
	}

	@KafkaListener(topics = "${job.pipeline.kafka.topic:job-submissions}", groupId = "${spring.kafka.consumer.group-id:job-workers}")
	public void consume(String jobId) {
		try {
			executionService.processJob(UUID.fromString(jobId));
		}
		catch (IllegalArgumentException ex) {
			log.error("Received invalid job id from Kafka: {}", jobId);
		}
	}

	public void publishToDlq(UUID jobId, String errorMessage) {
		kafkaTemplate.send(properties.getKafka().getDlqTopic(), jobId.toString(), errorMessage);
	}
}

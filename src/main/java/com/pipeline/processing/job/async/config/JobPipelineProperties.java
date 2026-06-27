package com.pipeline.processing.job.async.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "job.pipeline")
public class JobPipelineProperties {

	private String dispatcher = "in-process";
	private int workerPoolSize = 4;
	private long pollIntervalMs = 500;
	private Kafka kafka = new Kafka();

	public String getDispatcher() {
		return dispatcher;
	}

	public void setDispatcher(String dispatcher) {
		this.dispatcher = dispatcher;
	}

	public int getWorkerPoolSize() {
		return workerPoolSize;
	}

	public void setWorkerPoolSize(int workerPoolSize) {
		this.workerPoolSize = workerPoolSize;
	}

	public long getPollIntervalMs() {
		return pollIntervalMs;
	}

	public void setPollIntervalMs(long pollIntervalMs) {
		this.pollIntervalMs = pollIntervalMs;
	}

	public Kafka getKafka() {
		return kafka;
	}

	public void setKafka(Kafka kafka) {
		this.kafka = kafka;
	}

	public static class Kafka {

		private String topic = "job-submissions";
		private String dlqTopic = "job-dead-letter";

		public String getTopic() {
			return topic;
		}

		public void setTopic(String topic) {
			this.topic = topic;
		}

		public String getDlqTopic() {
			return dlqTopic;
		}

		public void setDlqTopic(String dlqTopic) {
			this.dlqTopic = dlqTopic;
		}
	}
}

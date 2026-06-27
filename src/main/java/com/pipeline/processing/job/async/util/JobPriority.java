package com.pipeline.processing.job.async.util;

public enum JobPriority {
	LOW(1),
	NORMAL(5),
	HIGH(10),
	CRITICAL(20);

	private final int weight;

	JobPriority(int weight) {
		this.weight = weight;
	}

	public int getWeight() {
		return weight;
	}
}

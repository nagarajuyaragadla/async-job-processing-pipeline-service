package com.pipeline.processing.job.async.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "dead_letter_jobs")
public class DeadLetterEntry {

	@Id
	private UUID id;

	@Column(nullable = false)
	private UUID jobId;

	@Lob
	@Column(nullable = false)
	private String payload;

	@Column(nullable = false)
	private int attemptCount;

	@Lob
	@Column(nullable = false)
	private String lastError;

	@Column(nullable = false)
	private Instant deadLetteredAt;

	@PrePersist
	void onCreate() {
		if (deadLetteredAt == null) {
			deadLetteredAt = Instant.now();
		}
	}

	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public UUID getJobId() {
		return jobId;
	}

	public void setJobId(UUID jobId) {
		this.jobId = jobId;
	}

	public String getPayload() {
		return payload;
	}

	public void setPayload(String payload) {
		this.payload = payload;
	}

	public int getAttemptCount() {
		return attemptCount;
	}

	public void setAttemptCount(int attemptCount) {
		this.attemptCount = attemptCount;
	}

	public String getLastError() {
		return lastError;
	}

	public void setLastError(String lastError) {
		this.lastError = lastError;
	}

	public Instant getDeadLetteredAt() {
		return deadLetteredAt;
	}
}

package com.pipeline.processing.job.async.entity;

import java.time.Instant;
import java.util.UUID;

import com.pipeline.processing.job.async.util.JobPriority;
import com.pipeline.processing.job.async.util.JobStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "jobs")
public class JobEntity {

	@Id
	private UUID id;

	@Lob
	@Column(nullable = false)
	private String payload;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private JobPriority priority;

	@Column(nullable = false)
	private int priorityWeight;

	@Column(nullable = false)
	private int maxRetries;

	@Column(nullable = false)
	private long timeoutPerAttemptMs;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private JobStatus status;

	@Column(nullable = false)
	private int attemptCount;

	@Lob
	private String lastError;

	@Lob
	private String resultPayload;

	@Column(nullable = false)
	private Instant createdAt;

	@Column(nullable = false)
	private Instant updatedAt;

	private Instant startedAt;

	private Instant completedAt;

	@Version
	private long version;

	@PrePersist
	void onCreate() {
		Instant now = Instant.now();
		createdAt = now;
		updatedAt = now;
	}

	@PreUpdate
	void onUpdate() {
		updatedAt = Instant.now();
	}

	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public String getPayload() {
		return payload;
	}

	public void setPayload(String payload) {
		this.payload = payload;
	}

	public JobPriority getPriority() {
		return priority;
	}

	public void setPriority(JobPriority priority) {
		this.priority = priority;
		this.priorityWeight = priority.getWeight();
	}

	public int getPriorityWeight() {
		return priorityWeight;
	}

	public int getMaxRetries() {
		return maxRetries;
	}

	public void setMaxRetries(int maxRetries) {
		this.maxRetries = maxRetries;
	}

	public long getTimeoutPerAttemptMs() {
		return timeoutPerAttemptMs;
	}

	public void setTimeoutPerAttemptMs(long timeoutPerAttemptMs) {
		this.timeoutPerAttemptMs = timeoutPerAttemptMs;
	}

	public JobStatus getStatus() {
		return status;
	}

	public void setStatus(JobStatus status) {
		this.status = status;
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

	public String getResultPayload() {
		return resultPayload;
	}

	public void setResultPayload(String resultPayload) {
		this.resultPayload = resultPayload;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public Instant getStartedAt() {
		return startedAt;
	}

	public void setStartedAt(Instant startedAt) {
		this.startedAt = startedAt;
	}

	public Instant getCompletedAt() {
		return completedAt;
	}

	public void setCompletedAt(Instant completedAt) {
		this.completedAt = completedAt;
	}

	public long getVersion() {
		return version;
	}
}

package com.pipeline.processing.job.async.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.pipeline.processing.job.async.entity.JobEntity;
import com.pipeline.processing.job.async.util.JobStatus;

public interface JobRepository extends JpaRepository<JobEntity, UUID> {

	List<JobEntity> findTop100ByStatusOrderByPriorityWeightDescCreatedAtAsc(JobStatus status);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("UPDATE JobEntity j SET j.status = :newStatus WHERE j.id = :jobId AND j.status = :expectedStatus")
	int updateStatusIfExpected(
			@Param("jobId") UUID jobId,
			@Param("expectedStatus") JobStatus expectedStatus,
			@Param("newStatus") JobStatus newStatus);

	long countByStatus(JobStatus status);

	List<JobEntity> findByStatus(JobStatus status);

	Optional<JobEntity> findByIdAndStatus(UUID id, JobStatus status);
}

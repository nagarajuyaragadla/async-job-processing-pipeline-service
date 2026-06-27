package com.pipeline.processing.job.async.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pipeline.processing.job.async.entity.DeadLetterEntry;

public interface DeadLetterRepository extends JpaRepository<DeadLetterEntry, UUID> {
}

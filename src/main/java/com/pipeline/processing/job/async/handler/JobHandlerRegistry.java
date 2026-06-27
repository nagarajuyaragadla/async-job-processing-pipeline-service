package com.pipeline.processing.job.async.handler;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;

@Component
public class JobHandlerRegistry {

	private final Map<String, JobHandler> handlersByType;
	private final JobHandler defaultHandler;

	public JobHandlerRegistry(List<JobHandler> handlers) {
		this.handlersByType = handlers.stream()
				.collect(Collectors.toMap(JobHandler::getType, Function.identity(), (a, b) -> a));
		this.defaultHandler = handlersByType.getOrDefault("default",
				handlers.isEmpty() ? null : handlers.get(0));
	}

	public JsonNode execute(JsonNode payload) throws Exception {
		String type = payload.hasNonNull("type") ? payload.get("type").asText() : "default";
		JobHandler handler = handlersByType.getOrDefault(type, defaultHandler);
		if (handler == null) {
			throw new IllegalStateException("No job handler registered for type: " + type);
		}
		return handler.handle(payload);
	}
}

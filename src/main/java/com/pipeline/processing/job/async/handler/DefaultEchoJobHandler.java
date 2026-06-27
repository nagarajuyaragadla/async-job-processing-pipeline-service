package com.pipeline.processing.job.async.handler;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

@Component
public class DefaultEchoJobHandler implements JobHandler {

	private final ObjectMapper objectMapper;

	public DefaultEchoJobHandler(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	@Override
	public String getType() {
		return "default";
	}

	@Override
	public JsonNode handle(JsonNode payload) throws Exception {
		String action = payload.hasNonNull("action") ? payload.get("action").asText() : "echo";

		return switch (action) {
			case "echo" -> buildResult("echo", payload);
			case "fail" -> throw new IllegalStateException("Simulated job failure");
			case "slow" -> {
				long delayMs = payload.has("delayMs") ? payload.get("delayMs").asLong(2000) : 2000L;
				Thread.sleep(delayMs);
				yield buildResult("slow", payload);
			}
			default -> buildResult(action, payload);
		};
	}

	private ObjectNode buildResult(String action, JsonNode payload) {
		ObjectNode result = objectMapper.createObjectNode();
		result.put("action", action);
		result.put("processed", true);
		result.set("input", payload);
		return result;
	}
}

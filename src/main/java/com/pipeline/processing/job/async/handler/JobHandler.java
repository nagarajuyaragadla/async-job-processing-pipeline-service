package com.pipeline.processing.job.async.handler;

import com.fasterxml.jackson.databind.JsonNode;

public interface JobHandler {

	String getType();

	JsonNode handle(JsonNode payload) throws Exception;
}

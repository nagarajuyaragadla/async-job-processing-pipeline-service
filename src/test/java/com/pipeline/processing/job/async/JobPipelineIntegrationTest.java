package com.pipeline.processing.job.async;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class JobPipelineIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void submitJob_processesToSuccess() throws Exception {
		String body = """
				{
				  "payload": { "action": "echo", "message": "hello" },
				  "priority": "HIGH",
				  "maxRetries": 2,
				  "timeoutPerAttemptMs": 5000
				}
				""";

		MvcResult submitResult = mockMvc.perform(post("/api/v1/jobs")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isAccepted())
				.andExpect(jsonPath("$.jobId").exists())
				.andExpect(jsonPath("$.status").value("QUEUED"))
				.andReturn();

		String jobId = com.jayway.jsonpath.JsonPath.read(submitResult.getResponse().getContentAsString(), "$.jobId");

		await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
				mockMvc.perform(get("/api/v1/jobs/{jobId}", jobId))
						.andExpect(status().isOk())
						.andExpect(jsonPath("$.status").value("SUCCEEDED"))
						.andExpect(jsonPath("$.attemptCount").value(1))
						.andExpect(jsonPath("$.resultPayload.processed").value(true)));
	}

	@Test
	void failingJob_movesToDeadLetterAfterRetries() throws Exception {
		String body = """
				{
				  "payload": { "action": "fail" },
				  "maxRetries": 1,
				  "timeoutPerAttemptMs": 5000
				}
				""";

		MvcResult submitResult = mockMvc.perform(post("/api/v1/jobs")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isAccepted())
				.andReturn();

		String jobId = com.jayway.jsonpath.JsonPath.read(submitResult.getResponse().getContentAsString(), "$.jobId");

		await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
				mockMvc.perform(get("/api/v1/jobs/{jobId}", jobId))
						.andExpect(status().isOk())
						.andExpect(jsonPath("$.status").value("DEAD_LETTERED"))
						.andExpect(jsonPath("$.lastError").exists()));
	}

	@Test
	void cancelJob_cancelsQueuedJob() throws Exception {
		String body = """
				{
				  "payload": { "action": "slow", "delayMs": 60000 },
				  "timeoutPerAttemptMs": 120000
				}
				""";

		MvcResult submitResult = mockMvc.perform(post("/api/v1/jobs")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isAccepted())
				.andReturn();

		String jobId = com.jayway.jsonpath.JsonPath.read(submitResult.getResponse().getContentAsString(), "$.jobId");

		mockMvc.perform(delete("/api/v1/operations/jobs/{jobId}", jobId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("CANCELLED"));
	}

	@Test
	void drainEndpoint_returnsResponse() throws Exception {
		mockMvc.perform(get("/api/v1/operations/drain"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cancelledCount").isNumber())
				.andExpect(jsonPath("$.message").exists());
	}

	@Test
	void getUnknownJob_returns404() throws Exception {
		mockMvc.perform(get("/api/v1/jobs/{jobId}", UUID.randomUUID()))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.errorCode").value("JOB_NOT_FOUND"));
	}

	@Test
	void queueDepth_returnsCounts() throws Exception {
		mockMvc.perform(get("/api/v1/operations/queue-depth"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.queued").isNumber())
				.andExpect(jsonPath("$.totalPending").isNumber());
	}
}

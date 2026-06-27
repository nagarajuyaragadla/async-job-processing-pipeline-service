package com.pipeline.processing.job.async.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;

@Configuration
public class OpenApiConfig {

	@Value("${server.port:8081}")
	private int serverPort;

	@Bean
	OpenAPI jobPipelineOpenApi() {
		return new OpenAPI()
				.info(new Info()
						.title("Async Job Processing Pipeline API")
						/*.description("""
								Production-ready REST API for asynchronous job processing.

								**Workflow**
								1. Submit a job via `POST /api/v1/jobs` — returns a job ID immediately (HTTP 202).
								2. Poll `GET /api/v1/jobs/{jobId}` for lifecycle state, attempt count, errors, and result.
								3. Use operations endpoints to inspect queue depth, drain, or cancel pending work.

								**Job payload actions (default handler)**
								- `echo` — returns the input payload
								- `fail` — simulates a failure (triggers retry / dead-letter)
								- `slow` — sleeps for `delayMs` then completes
								""") */
						.version("1.0.0")
						/*.contact(new Contact()
								.name("Pipeline Team")
								.email("pipeline@example.com")) */
						.license(new License()
								.name("Apache 2.0")
								.url("https://www.apache.org/licenses/LICENSE-2.0")))
				/*.servers(List.of(
						new Server()
								.url("http://localhost:" + serverPort)
								.description("Local development"))) */
				.tags(List.of(
						new Tag()
								.name("Jobs")
								.description("Submit jobs and query lifecycle status"),
						new Tag()
								.name("Operations")
								.description("Queue visibility and operational controls (drain, cancel)")));
	}
}

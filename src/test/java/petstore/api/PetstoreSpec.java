package petstore.api;

import java.time.Duration;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.LogConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/** What every request has in common: the address, JSON, a time limit and logging when a check fails. */
final class PetstoreSpec {

	private static final String BASE_URL = System.getProperty("url", "https://petstore.swagger.io/v2");
	private static final Duration TIMEOUT = Duration.ofSeconds(20);

	private static final RestAssuredConfig CONFIG = RestAssuredConfig.config()
			.httpClient(HttpClientConfig.httpClientConfig().connectTimeout(TIMEOUT).readTimeout(TIMEOUT))
			.logConfig(LogConfig.logConfig().enableLoggingOfRequestAndResponseIfValidationFails());

	private PetstoreSpec() {
	}

	static RequestSpecification request() {
		return new RequestSpecBuilder()
				.setConfig(CONFIG)
				.setBaseUri(BASE_URL)
				.setContentType(ContentType.JSON)
				.setAccept(ContentType.JSON)
				.build();
	}
}

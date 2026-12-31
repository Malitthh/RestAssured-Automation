package petstore.api;

import static io.restassured.RestAssured.given;
import static org.awaitility.Awaitility.await;

import io.restassured.config.HttpClientConfig;
import io.restassured.config.LogConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.time.Duration;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** The connection to the Petstore: what all requests have in common, and how long we wait for an answer. */
public final class Petstore {

    private static final String BASE_URL = "https://petstore.swagger.io/v2";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(20);
    private static final Duration PATIENCE = Duration.ofSeconds(30);
    private static final Duration PAUSE = Duration.ofSeconds(1);

    // "The server is busy" comes from the network in front of the API, so it says nothing about the API itself.
    private static final Set<Integer> GATEWAY_ERRORS = Set.of(502, 503, 504);

    private static final RestAssuredConfig CONFIG = RestAssuredConfig.config()
            .httpClient(HttpClientConfig.httpClientConfig()
                    .connectTimeout(REQUEST_TIMEOUT)
                    .readTimeout(REQUEST_TIMEOUT))
            .logConfig(LogConfig.logConfig().enableLoggingOfRequestAndResponseIfValidationFails());

    /**
     * Sends a request, and sends it again after a gateway error. A repeated POST is safe here: every test chooses
     * the id itself, so the second one can't make a second pet.
     */
    Response send(Function<RequestSpecification, Response> request) {
        return await("an answer from the Petstore")
                .atMost(PATIENCE)
                .pollInterval(PAUSE)
                .until(() -> request.apply(newRequest()), answer -> !GATEWAY_ERRORS.contains(answer.statusCode()));
    }

    /**
     * Repeats a request until the answer is the expected one. The Petstore runs on several servers, and a change
     * takes a moment to reach all of them.
     */
    public Response waitUntil(String description, Supplier<Response> request, Predicate<Response> expected) {
        return await(description).atMost(PATIENCE).pollInterval(PAUSE).until(request::get, expected);
    }

    private static RequestSpecification newRequest() {
        return given().config(CONFIG)
                .baseUri(BASE_URL)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
    }
}

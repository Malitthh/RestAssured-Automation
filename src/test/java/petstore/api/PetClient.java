package petstore.api;

import static io.restassured.RestAssured.given;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Predicate;
import java.util.function.Supplier;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import petstore.model.Pet;

/** One method for each /pet request. The methods only send; the tests do the checking. */
public class PetClient {

	/** "The server is busy" answers. They come from the network in front of the API, not from the API itself. */
	private static final Set<Integer> GATEWAY_ERRORS = Set.of(502, 503, 504);
	private static final Duration PATIENCE = Duration.ofSeconds(30);

	private final Queue<Long> createdIds = new ConcurrentLinkedQueue<>();

	public Response create(Pet pet) {
		createdIds.add(pet.id());
		return send(() -> given(PetstoreSpec.request()).body(pet).post("/pet"));
	}

	/** Sends any text as the body, for tests that send something wrong on purpose. */
	public Response createRaw(ContentType contentType, String body) {
		return send(() -> given(PetstoreSpec.request()).contentType(contentType).body(body).post("/pet"));
	}

	public Response get(long id) {
		return send(() -> given(PetstoreSpec.request()).get("/pet/{id}", id));
	}

	public Response update(Pet pet) {
		return send(() -> given(PetstoreSpec.request()).body(pet).put("/pet"));
	}

	public Response updateWithForm(long id, String name, String status) {
		return send(() -> given(PetstoreSpec.request())
				.contentType(ContentType.URLENC)
				.formParam("name", name)
				.formParam("status", status)
				.post("/pet/{id}", id));
	}

	public Response delete(long id) {
		return send(() -> given(PetstoreSpec.request()).delete("/pet/{id}", id));
	}

	public Response findByStatus(String status) {
		return send(() -> given(PetstoreSpec.request()).queryParam("status", status).get("/pet/findByStatus"));
	}

	/**
	 * A change can take a moment to show up. This repeats the request until the answer is the expected one, and fails
	 * the test after 30 seconds.
	 */
	public Response waitUntil(String description, Supplier<Response> request, Predicate<Response> expected) {
		return await(description).atMost(PATIENCE).pollInterval(Duration.ofSeconds(1))
				.until(request::get, expected);
	}

	/** Removes the pets that the tests made. A pet that is gone already is fine. */
	public void deleteCreatedPets() {
		createdIds.forEach(this::delete);
		createdIds.clear();
	}

	private Response send(Supplier<Response> request) {
		return await("an answer from the Petstore").atMost(PATIENCE).pollInterval(Duration.ofSeconds(1))
				.until(request::get, response -> !GATEWAY_ERRORS.contains(response.statusCode()));
	}
}

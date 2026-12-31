package petstore.tests;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;

import org.testng.annotations.Test;

import io.restassured.http.ContentType;
import petstore.model.PetData;

/** Requests that the API must refuse. */
public class WrongRequestTest extends BaseTest {

	@Test(groups = "smoke", description = "Reading a pet that doesn't exist gives 404 and a clear message")
	public void unknownPetIsNotFound() {
		pets.get(PetData.newId())
				.then().statusCode(404)
				.body(matchesJsonSchemaInClasspath("schemas/error.json"))
				.body("message", equalTo("Pet not found"));
	}

	@Test(description = "Deleting a pet that doesn't exist gives 404")
	public void unknownPetCannotBeDeleted() {
		pets.delete(PetData.newId()).then().statusCode(404);
	}

	@Test(description = "JSON that stops halfway gives 400")
	public void brokenJsonIsRefused() {
		pets.createRaw(ContentType.JSON, "{\"id\": 1, \"name\": ")
				.then().statusCode(400)
				.body(matchesJsonSchemaInClasspath("schemas/error.json"));
	}

	@Test(description = "A plain text body gives 415, unsupported media type")
	public void plainTextIsRefused() {
		pets.createRaw(ContentType.TEXT, "a pet called Rex").then().statusCode(415);
	}
}

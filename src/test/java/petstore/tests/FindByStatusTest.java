package petstore.tests;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;

import org.testng.annotations.Test;

import io.restassured.response.Response;
import petstore.model.Pet;
import petstore.model.PetData;

public class FindByStatusTest extends BaseTest {

	@Test(groups = "smoke", description = "A pending pet is in the list of pending pets")
	public void petIsFoundByItsStatus() {
		Pet pet = PetData.newPet().withStatus("pending");
		pets.create(pet).then().statusCode(200);

		Response found = pets.waitUntil("the new pet in the pending list", () -> pets.findByStatus("pending"),
				response -> contains(response, pet));

		found.then().body("status", everyItem(is("pending")));
		assertThat(found.jsonPath().getObject("find { it.id == " + pet.id() + "L }", Pet.class)).isEqualTo(pet);
	}

	@Test(description = "A pet that is sold moves from the pending list to the sold list")
	public void soldPetChangesList() {
		Pet pet = PetData.newPet().withStatus("pending");
		pets.create(pet).then().statusCode(200);
		pets.waitUntil("the new pet in the pending list", () -> pets.findByStatus("pending"),
				response -> contains(response, pet));

		pets.update(pet.withStatus("sold")).then().statusCode(200);

		pets.waitUntil("the pet in the sold list", () -> pets.findByStatus("sold"),
				response -> contains(response, pet));
		pets.waitUntil("the pet gone from the pending list", () -> pets.findByStatus("pending"),
				response -> response.statusCode() == 200 && !contains(response, pet));
	}

	private static boolean contains(Response response, Pet pet) {
		return response.statusCode() == 200 && response.jsonPath().getList("id", Long.class).contains(pet.id());
	}
}

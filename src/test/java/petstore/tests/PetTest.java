package petstore.tests;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Iterator;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import petstore.model.Pet;
import petstore.model.PetData;

/** Create, read, update and delete a pet. */
public class PetTest extends BaseTest {

	@DataProvider(name = "petsFromFile", parallel = true)
	public Iterator<Object[]> petsFromFile() {
		return PetData.petsFromFile().stream().map(pet -> new Object[] { pet }).iterator();
	}

	@Test(dataProvider = "petsFromFile", description = "Every pet in pet-store.json can be created and read back")
	public void createdPetCanBeReadBack(Pet pet) {
		Pet created = pets.create(pet)
				.then().statusCode(200)
				.body(matchesJsonSchemaInClasspath("schemas/pet.json"))
				.extract().as(Pet.class);
		assertThat(created).isEqualTo(pet);

		Pet read = pets.waitUntil("the new pet", () -> pets.get(pet.id()), response -> response.statusCode() == 200)
				.then().body(matchesJsonSchemaInClasspath("schemas/pet.json"))
				.extract().as(Pet.class);
		assertThat(read).isEqualTo(pet);
	}

	@Test(groups = "smoke", description = "PUT replaces the name and the status")
	public void petCanBeUpdated() {
		Pet pet = PetData.newPet();
		pets.create(pet).then().statusCode(200);
		Pet changed = pet.withName("Bravo Sherry").withStatus("sold");

		Pet answer = pets.update(changed).then().statusCode(200).extract().as(Pet.class);

		assertThat(answer).isEqualTo(changed);
		pets.waitUntil("the changed pet", () -> pets.get(pet.id()),
				response -> response.statusCode() == 200 && response.as(Pet.class).equals(changed));
	}

	@Test(description = "The form request changes the name and the status, and nothing else")
	public void petCanBeUpdatedWithAForm() {
		Pet pet = PetData.newPet();
		pets.create(pet).then().statusCode(200);

		pets.updateWithForm(pet.id(), "Tommy", "pending").then().statusCode(200);

		Pet changed = pet.withName("Tommy").withStatus("pending");
		pets.waitUntil("the changed pet", () -> pets.get(pet.id()),
				response -> response.statusCode() == 200 && response.as(Pet.class).equals(changed));
	}

	@Test(description = "A deleted pet can't be found any more")
	public void deletedPetIsGone() {
		Pet pet = PetData.newPet();
		pets.create(pet).then().statusCode(200);
		pets.waitUntil("the new pet", () -> pets.get(pet.id()), response -> response.statusCode() == 200);

		pets.delete(pet.id()).then().statusCode(200);

		pets.waitUntil("404 for the deleted pet", () -> pets.get(pet.id()), response -> response.statusCode() == 404);
	}
}

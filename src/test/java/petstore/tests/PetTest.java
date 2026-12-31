package petstore.tests;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Iterator;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import petstore.data.PetData;
import petstore.data.Risk;
import petstore.model.Pet;

/** Create, read, update and delete a pet. */
public class PetTest extends BaseTest {

    @DataProvider(parallel = true)
    public Iterator<Pet> petsFromFile() {
        return PetData.petsFromFile().iterator();
    }

    @Test(
            groups = Risk.STOCK,
            dataProvider = "petsFromFile",
            description = "Every pet in pet-store.json can be created and read back")
    public void createdPetCanBeReadBack(Pet pet) {
        Pet created = pets.create(pet).then().statusCode(200).extract().as(Pet.class);
        assertThat(created).isEqualTo(pet);

        Pet read = petstore.waitUntil("the new pet", () -> pets.get(pet.id()), response -> response.statusCode() == 200)
                .as(Pet.class);
        assertThat(read).isEqualTo(pet);
    }

    @Test(
            groups = {Risk.STOCK, "smoke"},
            description = "PUT replaces the name and the status")
    public void petCanBeUpdated() {
        Pet pet = PetData.newPet();
        pets.create(pet).then().statusCode(200);
        Pet changed = pet.withName("Bravo Sherry").withStatus("sold");

        Pet answer = pets.update(changed).then().statusCode(200).extract().as(Pet.class);

        assertThat(answer).isEqualTo(changed);
        petstore.waitUntil(
                "the changed pet",
                () -> pets.get(pet.id()),
                response ->
                        response.statusCode() == 200 && response.as(Pet.class).equals(changed));
    }

    @Test(groups = Risk.STOCK, description = "The form request changes the name and the status, and nothing else")
    public void petCanBeUpdatedWithAForm() {
        Pet pet = PetData.newPet();
        pets.create(pet).then().statusCode(200);

        pets.updateWithForm(pet.id(), "Tommy", "pending").then().statusCode(200);

        Pet changed = pet.withName("Tommy").withStatus("pending");
        petstore.waitUntil(
                "the changed pet",
                () -> pets.get(pet.id()),
                response ->
                        response.statusCode() == 200 && response.as(Pet.class).equals(changed));
    }

    @Test(groups = Risk.STOCK, description = "A deleted pet can't be found any more")
    public void deletedPetIsGone() {
        Pet pet = PetData.newPet();
        pets.create(pet).then().statusCode(200);
        petstore.waitUntil("the new pet", () -> pets.get(pet.id()), response -> response.statusCode() == 200);

        pets.delete(pet.id()).then().statusCode(200);

        petstore.waitUntil(
                "404 for the deleted pet", () -> pets.get(pet.id()), response -> response.statusCode() == 404);
    }
}

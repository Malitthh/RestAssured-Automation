package petstore.tests;

import static org.hamcrest.Matchers.equalTo;

import io.restassured.http.ContentType;
import org.testng.annotations.Test;
import petstore.data.Ids;
import petstore.data.PetData;
import petstore.data.Risk;
import petstore.report.KnownIssue;

public class WrongRequestTest extends BaseTest {

    @Test(
            groups = {Risk.ERRORS, "smoke"},
            description = "Reading a pet that doesn't exist gives 404 and a clear message")
    public void unknownPetIsNotFound() {
        pets.get(Ids.newId()).then().statusCode(404).body("message", equalTo("Pet not found"));
    }

    @Test(groups = Risk.ERRORS, description = "Deleting a pet that doesn't exist gives 404")
    public void unknownPetCannotBeDeleted() {
        pets.delete(Ids.newId()).then().statusCode(404);
    }

    @Test(groups = Risk.ERRORS, description = "JSON that stops halfway gives 400")
    public void brokenJsonIsRefused() {
        pets.createRaw(ContentType.JSON, "{\"id\": 1, \"name\": ").then().statusCode(400);
    }

    @Test(groups = Risk.ERRORS, description = "A plain text body gives 415, unsupported media type")
    public void plainTextIsRefused() {
        pets.createRaw(ContentType.TEXT, "a pet called Rex").then().statusCode(415);
    }

    @KnownIssue("KI-6")
    @Test(
            groups = Risk.ERRORS,
            description = "Text in place of a number is a mistake of the caller, so 400 and not 500")
    public void textAsIdIsRefused() {
        pets.createRaw(ContentType.JSON, "{\"id\": \"abc\", \"name\": \"Rex\", \"photoUrls\": []}")
                .then()
                .statusCode(400);
    }

    @KnownIssue("KI-7")
    @Test(groups = Risk.ERRORS, description = "An address with a wrong id gives 400, as the API docs promise")
    public void wrongIdInTheAddressIsRefused() {
        pets.get("abc").then().statusCode(400);
    }

    @KnownIssue("KI-8")
    @Test(groups = Risk.ERRORS, description = "A pet needs a name")
    public void petWithoutANameIsRefused() {
        pets.create(PetData.newPet().withName(null)).then().statusCode(405);
    }

    @KnownIssue("KI-9")
    @Test(groups = Risk.ERRORS, description = "An update of a pet that doesn't exist gives 404")
    public void unknownPetCannotBeUpdated() {
        pets.update(PetData.newPet()).then().statusCode(404);
    }
}

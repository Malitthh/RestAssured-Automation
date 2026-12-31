package petstore.tests;

import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.startsWith;

import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import petstore.data.PetData;
import petstore.data.Risk;
import petstore.data.UserData;
import petstore.model.Pet;
import petstore.model.User;
import petstore.report.KnownIssue;

public class AccessTest extends BaseTest {

    private final User user = UserData.newUser();

    @BeforeClass(alwaysRun = true)
    public void createUser() {
        users.create(user).then().statusCode(200);
        petstore.waitUntil("the user", () -> users.get(user.username()), response -> response.statusCode() == 200);
    }

    @Test(
            groups = {Risk.ACCESS, "smoke"},
            description = "A user logs in with the right password and gets a session")
    public void userLogsIn() {
        users.login(user.username(), user.password())
                .then()
                .statusCode(200)
                .body("message", startsWith("logged in user session:"));
    }

    @KnownIssue("KI-3")
    @Test(groups = Risk.ACCESS, description = "A wrong password is refused")
    public void wrongPasswordIsRefused() {
        users.login(user.username(), "wrong").then().statusCode(400);
    }

    @KnownIssue("KI-4")
    @Test(groups = Risk.ACCESS, description = "The API never gives a password back")
    public void passwordIsNotReadable() {
        users.get(user.username()).then().statusCode(200).body("password", nullValue());
    }

    @KnownIssue("KI-5")
    @Test(groups = Risk.ACCESS, description = "A visitor without a login can't delete a pet")
    public void strangerCannotDeleteAPet() {
        Pet pet = PetData.newPet();
        pets.create(pet).then().statusCode(200);
        petstore.waitUntil("the new pet", () -> pets.get(pet.id()), response -> response.statusCode() == 200);

        pets.delete(pet.id()).then().statusCode(401);
    }
}

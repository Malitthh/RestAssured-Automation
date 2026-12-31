package petstore.tests;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;
import petstore.data.Risk;
import petstore.data.UserData;
import petstore.model.User;

public class UserTest extends BaseTest {

    @Test(groups = Risk.USER, description = "A new user is stored with all details")
    public void createdUserCanBeReadBack() {
        User user = UserData.newUser();

        users.create(user).then().statusCode(200);

        assertThat(waitForUser(user.username())).isEqualTo(user);
    }

    @Test(groups = Risk.USER, description = "A change of the phone number changes nothing else")
    public void userCanBeUpdated() {
        User user = UserData.newUser();
        users.create(user).then().statusCode(200);
        waitForUser(user.username());
        User changed = user.withPhone("0119999999");

        users.update(changed).then().statusCode(200);

        petstore.waitUntil(
                "the changed user",
                () -> users.get(user.username()),
                response ->
                        response.statusCode() == 200 && response.as(User.class).equals(changed));
    }

    @Test(groups = Risk.USER, description = "A deleted user can't be found any more")
    public void deletedUserIsGone() {
        User user = UserData.newUser();
        users.create(user).then().statusCode(200);
        waitForUser(user.username());

        users.delete(user.username()).then().statusCode(200);

        petstore.waitUntil(
                "404 for the deleted user", () -> users.get(user.username()), response -> response.statusCode() == 404);
    }

    private User waitForUser(String username) {
        return petstore.waitUntil("the user", () -> users.get(username), response -> response.statusCode() == 200)
                .as(User.class);
    }
}

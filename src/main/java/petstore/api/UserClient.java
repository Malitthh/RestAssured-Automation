package petstore.api;

import io.restassured.response.Response;
import petstore.model.User;

/** One method for each /user request. */
public final class UserClient {

    private final Petstore petstore;
    private final CleanUp cleanUp;

    public UserClient(Petstore petstore, CleanUp cleanUp) {
        this.petstore = petstore;
        this.cleanUp = cleanUp;
    }

    public Response create(User user) {
        cleanUp.add(() -> delete(user.username()));
        return petstore.send(request -> request.body(user).post("/user"));
    }

    public Response get(String username) {
        return petstore.send(request -> request.get("/user/{username}", username));
    }

    public Response update(User user) {
        return petstore.send(request -> request.body(user).put("/user/{username}", user.username()));
    }

    public Response delete(String username) {
        return petstore.send(request -> request.delete("/user/{username}", username));
    }

    public Response login(String username, String password) {
        return petstore.send(request -> request.queryParam("username", username)
                .queryParam("password", password)
                .get("/user/login"));
    }
}

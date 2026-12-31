package petstore.api;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import petstore.model.Pet;

/** One method for each /pet request. The methods only send. The tests decide what is right. */
public final class PetClient {

    private final Petstore petstore;
    private final CleanUp cleanUp;

    public PetClient(Petstore petstore, CleanUp cleanUp) {
        this.petstore = petstore;
        this.cleanUp = cleanUp;
    }

    public Response create(Pet pet) {
        cleanUp.add(() -> delete(pet.id()));
        return petstore.send(request -> request.body(pet).post("/pet"));
    }

    /** Sends any text as the body, for tests that send something wrong on purpose. */
    public Response createRaw(ContentType contentType, String body) {
        return petstore.send(
                request -> request.contentType(contentType).body(body).post("/pet"));
    }

    public Response get(Object id) {
        return petstore.send(request -> request.get("/pet/{id}", id));
    }

    public Response update(Pet pet) {
        cleanUp.add(() -> delete(pet.id()));
        return petstore.send(request -> request.body(pet).put("/pet"));
    }

    public Response updateWithForm(long id, String name, String status) {
        return petstore.send(request -> request.contentType(ContentType.URLENC)
                .formParam("name", name)
                .formParam("status", status)
                .post("/pet/{id}", id));
    }

    public Response delete(long id) {
        return petstore.send(request -> request.delete("/pet/{id}", id));
    }

    public Response findByStatus(String status) {
        return petstore.send(request -> request.queryParam("status", status).get("/pet/findByStatus"));
    }
}

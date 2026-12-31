package petstore.api;

import io.restassured.response.Response;
import petstore.model.Order;

/** One method for each /store request. */
public final class OrderClient {

    private final Petstore petstore;
    private final CleanUp cleanUp;

    public OrderClient(Petstore petstore, CleanUp cleanUp) {
        this.petstore = petstore;
        this.cleanUp = cleanUp;
    }

    public Response place(Order order) {
        cleanUp.add(() -> delete(order.id()));
        return petstore.send(request -> request.body(order).post("/store/order"));
    }

    public Response placeNothing() {
        return petstore.send(request -> request.post("/store/order"));
    }

    public Response get(long id) {
        return petstore.send(request -> request.get("/store/order/{id}", id));
    }

    public Response delete(long id) {
        return petstore.send(request -> request.delete("/store/order/{id}", id));
    }

    public Response inventory() {
        return petstore.send(request -> request.get("/store/inventory"));
    }
}

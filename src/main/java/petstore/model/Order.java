package petstore.model;

/** An order for a pet, as the API sends and receives it. */
public record Order(long id, long petId, int quantity, String shipDate, String status, boolean complete) {

    public Order withQuantity(int newQuantity) {
        return new Order(id, petId, newQuantity, shipDate, status, complete);
    }
}

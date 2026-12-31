package petstore.data;

import petstore.model.Order;

public final class OrderData {

    private OrderData() {}

    public static Order newOrder() {
        return new Order(Ids.newId(), Ids.newId(), 1, "2030-01-15T10:00:00.000+00:00", "placed", false);
    }
}

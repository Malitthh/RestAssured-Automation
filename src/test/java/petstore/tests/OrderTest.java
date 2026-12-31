package petstore.tests;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import petstore.data.Ids;
import petstore.data.OrderData;
import petstore.data.Risk;
import petstore.model.Order;
import petstore.report.KnownIssue;

public class OrderTest extends BaseTest {

    @DataProvider(parallel = true)
    public Object[] allowedQuantities() {
        return new Object[] {1, Integer.MAX_VALUE};
    }

    @DataProvider(parallel = true)
    public Object[] impossibleQuantities() {
        return new Object[] {0, -1};
    }

    @Test(
            groups = {Risk.ORDER, "smoke"},
            dataProvider = "allowedQuantities",
            description = "An order is stored as it was placed, with the smallest and the largest quantity")
    public void placedOrderCanBeReadBack(int quantity) {
        Order order = OrderData.newOrder().withQuantity(quantity);

        Order answer = orders.place(order).then().statusCode(200).extract().as(Order.class);

        assertThat(answer).isEqualTo(order);
        Order stored = petstore.waitUntil(
                        "the new order", () -> orders.get(order.id()), response -> response.statusCode() == 200)
                .as(Order.class);
        assertThat(stored).isEqualTo(order);
    }

    @Test(groups = Risk.ORDER, description = "A cancelled order is gone")
    public void cancelledOrderIsGone() {
        Order order = OrderData.newOrder();
        orders.place(order).then().statusCode(200);
        petstore.waitUntil("the new order", () -> orders.get(order.id()), response -> response.statusCode() == 200);

        orders.delete(order.id()).then().statusCode(200);

        petstore.waitUntil(
                "404 for the cancelled order", () -> orders.get(order.id()), response -> response.statusCode() == 404);
    }

    @Test(groups = Risk.ORDER, description = "An order that doesn't exist gives 404 and a clear message")
    public void unknownOrderIsNotFound() {
        orders.get(Ids.newId()).then().statusCode(404).body("message", equalTo("Order not found"));
    }

    @Test(groups = Risk.ORDER, description = "A request without an order is refused")
    public void emptyRequestIsRefused() {
        orders.placeNothing().then().statusCode(400).body("message", equalTo("No data"));
    }

    @KnownIssue("KI-2")
    @Test(
            groups = Risk.ORDER,
            dataProvider = "impossibleQuantities",
            description = "Nobody can order zero pets or fewer")
    public void impossibleQuantityIsRefused(int quantity) {
        orders.place(OrderData.newOrder().withQuantity(quantity)).then().statusCode(400);
    }
}

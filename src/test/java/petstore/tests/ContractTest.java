package petstore.tests;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

import io.restassured.http.ContentType;
import org.testng.annotations.Test;
import petstore.data.Ids;
import petstore.data.OrderData;
import petstore.data.PetData;
import petstore.data.Risk;

/**
 * The shape of the answers: field names, types and allowed values. An app that uses the API breaks when one of them
 * changes, even if every value is still right.
 */
public class ContractTest extends BaseTest {

    @Test(groups = Risk.CONTRACT, description = "A pet has the documented fields")
    public void petHasTheDocumentedShape() {
        pets.create(PetData.newPet())
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body(matchesJsonSchemaInClasspath("schemas/pet.json"));
    }

    @Test(groups = Risk.CONTRACT, description = "An order has the documented fields")
    public void orderHasTheDocumentedShape() {
        orders.place(OrderData.newOrder())
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body(matchesJsonSchemaInClasspath("schemas/order.json"));
    }

    @Test(groups = Risk.CONTRACT, description = "The inventory has a number for each status")
    public void inventoryHasTheDocumentedShape() {
        orders.inventory()
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body(matchesJsonSchemaInClasspath("schemas/inventory.json"));
    }

    @Test(groups = Risk.CONTRACT, description = "An error has a code, a type and a message")
    public void errorHasTheDocumentedShape() {
        pets.get(Ids.newId())
                .then()
                .statusCode(404)
                .contentType(ContentType.JSON)
                .body(matchesJsonSchemaInClasspath("schemas/error.json"));
    }
}

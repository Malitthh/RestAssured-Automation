package petstore.tests;

import org.testng.annotations.AfterClass;
import org.testng.annotations.Listeners;
import petstore.api.CleanUp;
import petstore.api.OrderClient;
import petstore.api.PetClient;
import petstore.api.Petstore;
import petstore.api.UserClient;
import petstore.report.KnownIssueListener;

/** Gives the tests their clients, and deletes what the tests made. */
@Listeners(KnownIssueListener.class)
public abstract class BaseTest {

    private final CleanUp cleanUp = new CleanUp();

    protected final Petstore petstore = new Petstore();
    protected final PetClient pets = new PetClient(petstore, cleanUp);
    protected final OrderClient orders = new OrderClient(petstore, cleanUp);
    protected final UserClient users = new UserClient(petstore, cleanUp);

    @AfterClass(alwaysRun = true)
    public void cleanUp() {
        cleanUp.run();
    }
}
